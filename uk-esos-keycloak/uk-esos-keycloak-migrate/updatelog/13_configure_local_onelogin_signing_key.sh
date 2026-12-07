#!/bin/bash
# Supply the key and its calculated kid through the documented local .env file.
set +x
set -euo pipefail

fail() { printf 'Local One Login signing key: %s\n' "$1" >&2; exit 1; }
skip() { printf 'Skipping local One Login signing key: %s\n' "$1"; exit 0; }

[[ ${ONELOGIN_LOCAL_DEV_SIGNING_KEY_ENABLED:-} == true ]] || skip 'opt-in is not exactly true'
read -r startupCommand _ <<< "${STARTUP_COMMAND:-}"
[[ $startupCommand == start-dev ]] || skip 'STARTUP_COMMAND does not select start-dev'

hostname=${KC_HOSTNAME:-}
case "$hostname" in
    localhost|127.0.0.1|::1) ;;
    *)
        hostnamePattern='^https?://(localhost|127\.0\.0\.1|\[::1\])(:([0-9]{1,5}))?(/[^[:space:]?#]*)?$'
        [[ $hostname =~ $hostnamePattern ]] || skip 'KC_HOSTNAME is not a supported loopback hostname'
        if [[ -n ${BASH_REMATCH[3]} ]]; then
            port=$((10#${BASH_REMATCH[3]}))
            (( port > 0 && port <= 65535 )) || skip 'KC_HOSTNAME has an invalid port'
        fi
        ;;
esac
oneLoginUrl=${ONELOGIN_BASE_URL:-}
[[ ${oneLoginUrl%/} == https://oidc.integration.account.gov.uk ]] || skip 'ONELOGIN_BASE_URL is not the integration URL'

# All activation checks precede secret reads, dependency checks and HTTP calls.
expectedKid=${ONELOGIN_LOCAL_DEV_SIGNING_EXPECTED_KID:-}
[[ $expectedKid =~ ^[A-Za-z0-9_-]{43}$ ]] || fail 'Set EXPECTED_KID to the public-key ID calculated for the supplied private key; see the local setup guide'
for dependency in curl jq base64 mktemp tr; do
    command -v "$dependency" >/dev/null || fail "Missing dependency: $dependency"
done
httpPort=${KC_HTTP_PORT:-8080}
[[ $httpPort =~ ^[0-9]{1,5}$ ]] || fail 'KC_HTTP_PORT must be a valid port'
(( 10#$httpPort > 0 && 10#$httpPort <= 65535 )) || fail 'KC_HTTP_PORT must be a valid port'
baseUrl="http://localhost:$httpPort/auth"
umask 077
workDir=$(mktemp -d)
trap 'rm -rf -- "$workDir"' EXIT
trap 'exit 1' HUP INT TERM

decodePrivateKey() {
    local value=$1 output=$2
    [[ -n $value && $value =~ ^[A-Za-z0-9+/]*={0,2}$ && $((${#value} % 4)) == 0 ]] || fail 'Invalid base64 private key'
    printf '%s' "$value" | base64 -d > "$output" 2>/dev/null || fail 'Invalid base64 private key'
    [[ $(base64 < "$output" | tr -d '\r\n') == "$value" ]] || fail 'Noncanonical base64 private key'
    jq -en --rawfile pem "$output" '
        $pem | test("^\\s*-----BEGIN PRIVATE KEY-----\\s+[A-Za-z0-9+/=\\s]+-----END PRIVATE KEY-----\\s*$")
    ' >/dev/null 2>&1 || fail 'Expected one PRIVATE KEY PEM block'
}
decodePrivateKey "${ONELOGIN_LOCAL_DEV_SIGNING_PRIVATE_KEY_BASE64:-}" "$workDir/private.pem"

request() {
    local method=$1 path=$2 output=$3 status
    local -a arguments=(--silent --connect-timeout 5 --max-time 30 --request "$method"
        --header "@$workDir/headers" --output "$output" --write-out '%{http_code}')
    if [[ $# == 4 ]]; then arguments+=(--data-binary "@$4"); fi
    status=$(curl "${arguments[@]}" "$baseUrl$path" 2>/dev/null) || fail 'Admin API request failed'
    [[ $status =~ ^2[0-9][0-9]$ ]] || fail "Admin API returned HTTP $status"
}

[[ -n ${KEYCLOAK_ADMIN:-} && -n ${KEYCLOAK_ADMIN_PASSWORD:-} ]] || fail 'Keycloak admin credentials are required'
printf 'Content-Type: application/x-www-form-urlencoded\n' > "$workDir/headers"
jq -nj '["client_id=admin-cli", "grant_type=password",
    ("username=" + (env.KEYCLOAK_ADMIN | @uri)),
    ("password=" + (env.KEYCLOAK_ADMIN_PASSWORD | @uri))] | join("&")' > "$workDir/auth"
request POST /realms/master/protocol/openid-connect/token "$workDir/token.json" "$workDir/auth"
token=$(jq -er '.access_token | select(type == "string" and test("^[A-Za-z0-9._-]+$"))' \
    "$workDir/token.json" 2>/dev/null) || fail 'Admin authentication did not return an access token'
printf 'Authorization: Bearer %s\nContent-Type: application/json\n' "$token" > "$workDir/headers"
unset token

readComponent() {
    request GET /admin/realms/uk-esos/components "$workDir/components.json"
    jq -e 'type == "array"' "$workDir/components.json" >/dev/null 2>&1 || fail 'Invalid component response'
    jq '[.[] | select(.name == "onelogin-local-dev-rsa")]' "$workDir/components.json" > "$workDir/matches.json"
    local count
    count=$(jq length "$workDir/matches.json")
    (( count <= 1 )) || fail 'Multiple same-name local signing components exist'
    componentId=''
    if (( count == 1 )); then
        jq -e '.[0] | .providerId == "rsa" and .providerType == "org.keycloak.keys.KeyProvider"
            and .parentId == "uk-esos" and (.id | type == "string" and length > 0)' \
            "$workDir/matches.json" >/dev/null || fail 'The named component has an incompatible provider identity'
        componentId=$(jq -r '.[0].id' "$workDir/matches.json")
    fi
}
readKeys() {
    request GET /admin/realms/uk-esos/keys "$workDir/keys.json"
    jq -e '(.keys | type == "array") and (.active | type == "object")' "$workDir/keys.json" \
        >/dev/null 2>&1 || fail 'Invalid realm-key response'
}
readComponent
readKeys
jq -e --arg id "$componentId" '[.keys[] | select(.providerId != $id and .status == "ACTIVE"
    and .use == "SIG" and .algorithm == "RS256" and .providerPriority >= 200)] | length == 0' \
    "$workDir/keys.json" >/dev/null || fail 'A competing active RS256 provider has priority 200 or higher'
jq -e --arg id "$componentId" '[.keys[] | select(.providerId == $id and .use != "SIG")] | length == 0' \
    "$workDir/keys.json" >/dev/null || fail 'The named local provider is not a signing-key provider'
sameKey=$(jq -r --arg id "$componentId" --arg kid "$expectedKid" \
    '[.keys[] | select(.providerId == $id)] | length == 1 and .[0].kid == $kid' "$workDir/keys.json")
sameSettings=$(jq -r '.[0].config | .priority == ["200"] and .enabled == ["true"]
    and .active == ["true"] and .algorithm == ["RS256"]' "$workDir/matches.json")

result='already configured'
if [[ $sameKey != true || $sameSettings != true ]]; then
    # On key replacement, clear the stored certificate so Keycloak generates a matching one.
    jq -n --rawfile privateKey "$workDir/private.pem" \
        --arg id "$componentId" --arg sameKey "$sameKey" '{
        name: "onelogin-local-dev-rsa", providerId: "rsa", providerType: "org.keycloak.keys.KeyProvider",
        parentId: "uk-esos", config: {priority: ["200"], enabled: ["true"], active: ["true"],
            keyUse: ["SIG"], algorithm: ["RS256"], privateKey: [$privateKey]}
    } | if $id != "" and $sameKey != "true" then .config.certificate = [] else . end' > "$workDir/payload.json"
    if [[ -n $componentId ]]; then
        componentPath=$(printf '%s' "$componentId" | jq -sRr @uri)
        request PUT "/admin/realms/uk-esos/components/$componentPath" "$workDir/response" "$workDir/payload.json"
    else
        request POST /admin/realms/uk-esos/components "$workDir/response" "$workDir/payload.json"
        readComponent
        [[ -n $componentId ]] || fail 'The local signing component was not created'
    fi
    result=configured
fi
readKeys
jq -e --arg id "$componentId" --arg kid "$expectedKid" '.active.RS256 == $kid and
    any(.keys[]; .providerId == $id and .kid == $kid and .status == "ACTIVE" and .use == "SIG"
        and .algorithm == "RS256" and .providerPriority == 200)' "$workDir/keys.json" \
    >/dev/null || fail 'The prepared key is not the active RS256 signing key'
printf 'Local One Login signing key %s\n' "$result"
