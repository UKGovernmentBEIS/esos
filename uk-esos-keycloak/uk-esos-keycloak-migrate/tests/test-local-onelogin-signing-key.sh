#!/bin/bash
set -euo pipefail
scriptDir=$(cd -- "$(dirname -- "$0")" && pwd)
migration="$scriptDir/../updatelog/13_configure_local_onelogin_signing_key.sh"
workDir=$(mktemp -d)
trap 'rm -rf -- "$workDir"' EXIT
mkdir "$workDir/bin"
kid=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA
privateKey=$(printf '%s\n' '-----BEGIN PRIVATE KEY-----' AQID '-----END PRIVATE KEY-----' | base64 | tr -d '\n')
checks=0
fail() { printf 'FAIL: %s\n' "$1" >&2; exit 1; }

cat > "$workDir/bin/curl" <<'MOCK'
#!/bin/bash
set -euo pipefail
method=GET
output=''
payload=''
url=''
while (($#)); do
    case "$1" in
        --request) method=$2; shift 2 ;;
        --output) output=$2; shift 2 ;;
        --data-binary) payload=${2#@}; shift 2 ;;
        --connect-timeout|--max-time|--header|--write-out) shift 2 ;;
        --silent) shift ;;
        *) url=$1; shift ;;
    esac
done
printf '%s %s\n' "$method" "$url" >> "$MOCK_DIR/calls"
if [[ ${MOCK_ERROR:-} == true ]]; then
    printf 'DO-NOT-PRINT-RESPONSE' > "$output"; printf 400; exit
fi
case "$method $url" in
    *'/token')
        # Form bodies must not append a newline to the password parameter.
        if [[ $(wc -l < "$payload") != 0 ]]; then
            printf '{"error":"invalid form body"}' > "$output"; printf 400; exit
        fi
        printf '{"access_token":"admin.test.token"}' > "$output" ;;
    'GET '*'/components') cp "$MOCK_DIR/components" "$output" ;;
    'GET '*'/keys') cp "$MOCK_DIR/keys" "$output" ;;
    'POST '*'/components'|'PUT '*'/components/'*)
        cp "$payload" "$MOCK_DIR/payload"
        cp "$MOCK_DIR/next-components" "$MOCK_DIR/components"
        cp "$MOCK_DIR/next-keys" "$MOCK_DIR/keys"
        : > "$output" ;;
    *) exit 95 ;;
esac
printf 200
MOCK
cat > "$workDir/bin/openssl" <<'MOCK'
#!/bin/bash
printf 'Forbidden runtime dependency\n' >> "$MOCK_DIR/forbidden"
exit 93
MOCK
cp "$workDir/bin/openssl" "$workDir/bin/python3"
cp "$workDir/bin/openssl" "$workDir/bin/python"
chmod +x "$workDir/bin/"*

resetMock() {
    : > "$workDir/calls"
    rm -f "$workDir/payload" "$workDir/forbidden"
    printf '[]' > "$workDir/components"
    printf '{"active":{},"keys":[]}' > "$workDir/keys"
    jq -n '[{id:"shared",name:"onelogin-local-dev-rsa",providerId:"rsa",
        providerType:"org.keycloak.keys.KeyProvider",parentId:"uk-esos",
        config:{priority:["200"],active:["true"],enabled:["true"],algorithm:["RS256"],privateKey:["**********"]}}]' \
        > "$workDir/next-components"
    jq -n --arg kid "$kid" '{active:{RS256:$kid},keys:[{providerId:"shared",kid:$kid,
        providerPriority:200,status:"ACTIVE",use:"SIG",algorithm:"RS256"}]}' > "$workDir/next-keys"
}
runMigration() {
    env -i PATH="$workDir/bin:/usr/bin:/bin" MOCK_DIR="$workDir" \
        ONELOGIN_LOCAL_DEV_SIGNING_KEY_ENABLED=true STARTUP_COMMAND=start-dev KC_HOSTNAME=localhost \
        ONELOGIN_BASE_URL=https://oidc.integration.account.gov.uk KEYCLOAK_ADMIN=admin KEYCLOAK_ADMIN_PASSWORD=test \
        ONELOGIN_LOCAL_DEV_SIGNING_EXPECTED_KID="$kid" ONELOGIN_LOCAL_DEV_SIGNING_PRIVATE_KEY_BASE64="$privateKey" \
        "$@" bash "$migration" > "$workDir/output" 2>&1
}
success() {
    runMigration "$@" || { cat "$workDir/output"; fail 'expected success'; }
    [[ ! -e $workDir/forbidden ]] || fail 'runtime invoked Python/OpenSSL'
    checks=$((checks + 1))
}
failure() {
    if runMigration "$@"; then fail 'expected failure'; fi
    [[ ! -e $workDir/forbidden ]] || fail 'runtime invoked Python/OpenSSL'
    checks=$((checks + 1))
}

# Every inactive/nonlocal case must skip before even malformed material reaches HTTP.
for setting in \
    'ONELOGIN_LOCAL_DEV_SIGNING_KEY_ENABLED=' 'ONELOGIN_LOCAL_DEV_SIGNING_KEY_ENABLED=false' \
    'ONELOGIN_LOCAL_DEV_SIGNING_KEY_ENABLED=True' 'STARTUP_COMMAND=' 'STARTUP_COMMAND=start --optimized' \
    'KC_HOSTNAME=' 'KC_HOSTNAME=https://sso.example.gov.uk' 'KC_HOSTNAME=localhost.evil.test' \
    'KC_HOSTNAME=http://localhost@evil.test' 'KC_HOSTNAME=http://evil@localhost' 'KC_HOSTNAME=http://localhost:0' \
    'KC_HOSTNAME=http://localhost:65536' 'KC_HOSTNAME=http://localhost:abc' 'KC_HOSTNAME=http://[::1' \
    'KC_HOSTNAME=http://localhost?x=1' 'ONELOGIN_BASE_URL=https://oidc.account.gov.uk'; do
    resetMock
    success "$setting" ONELOGIN_LOCAL_DEV_SIGNING_PRIVATE_KEY_BASE64=INVALID
    [[ ! -s $workDir/calls ]] || fail 'skip made an HTTP call'
done
for host in localhost 127.0.0.1 ::1 http://localhost:8091 https://127.0.0.1/auth 'http://[::1]:8091'; do
    resetMock
    success "KC_HOSTNAME=$host"
done
for setting in 'ONELOGIN_LOCAL_DEV_SIGNING_EXPECTED_KID=' 'ONELOGIN_LOCAL_DEV_SIGNING_EXPECTED_KID=bad' \
    'ONELOGIN_LOCAL_DEV_SIGNING_PRIVATE_KEY_BASE64=' 'ONELOGIN_LOCAL_DEV_SIGNING_PRIVATE_KEY_BASE64=!!!'; do
    resetMock
    failure "$setting"
    [[ ! -s $workDir/calls ]] || fail 'invalid input made an HTTP call'
done

resetMock
success
jq -e '.config.privateKey|type == "array"' "$workDir/payload" >/dev/null || fail 'invalid payload shape'
jq -e '.config|has("certificate")|not' "$workDir/payload" >/dev/null || fail 'creation should generate certificate'
rm "$workDir/payload"
success
[[ ! -e $workDir/payload ]] || fail 'unchanged component was written'

# A settings correction preserves the existing generated certificate.
jq '.[0].config.priority=["150"]' "$workDir/components" > "$workDir/changed"
mv "$workDir/changed" "$workDir/components"
success
jq -e '.config|has("certificate")|not' "$workDir/payload" >/dev/null || fail 'settings correction replaced certificate'
# A different key explicitly clears the old certificate.
jq '.keys[0].kid="old"' "$workDir/keys" > "$workDir/changed"
mv "$workDir/changed" "$workDir/keys"
success
jq -e '.config.certificate==[]' "$workDir/payload" >/dev/null || fail 'replacement retained old certificate'

for priority in 200 300; do
    resetMock
    jq --argjson priority "$priority" '.keys[0].providerId="competitor" | .keys[0].providerPriority=$priority' \
        "$workDir/next-keys" > "$workDir/keys"
    failure
    [[ ! -e $workDir/payload ]] || fail 'conflict caused a write'
done
for filter in '. + .' '.[0].providerId="rsa-generated"' '.[0].parentId="other"' '.[0].providerType="other"'; do
    resetMock
    jq "$filter" "$workDir/next-components" > "$workDir/components"
    failure
    [[ ! -e $workDir/payload ]] || fail 'incompatible components caused a write'
done
resetMock
failure MOCK_ERROR=true
if grep -q 'DO-NOT-PRINT-RESPONSE' "$workDir/output"; then fail 'HTTP error body disclosed'; fi
resetMock
jq '.active.RS256="wrong"' "$workDir/next-keys" > "$workDir/changed"
mv "$workDir/changed" "$workDir/next-keys"
failure
printf 'Passed %s Bash migration checks\n' "$checks"
