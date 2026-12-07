# UK ESOS Keycloak Config scripts

Contains scripts that should be executed in order to configure keycloak.

# Structure

## migrate_keycloak.sh script
Master script that should be executed in order to configure keycloak.
Scripts included in the changelog folder are declared here and executed conditionally.
Script internally checks for already executed scripts and run only those that have not previously run.
Scripts in the updatelog folder run on every startup configuration run, after the changelog scripts.

## migrate_keycloak_vars.sh script
Common variables that are used globally and variables that are modified among different environments (e.g. server urls) should be declared here
iin order to facilitate - among others - propagatation of keycloak configuration in different environments.

## changelog folder
Contains scripts that will be executed from the migrate_keycloak.sh master script.

## updatelog folder
Contains scripts that enforce configuration on every restart.
`12_enable_unmanaged_attributes.sh` ensures unmanaged attributes are enabled for the `uk-esos` realm,
preserving its existing user-profile configuration. It skips the update when already enabled.
Manual changes to this policy are corrected on the next startup configuration run.

`13_configure_local_onelogin_signing_key.sh` imports the shared local One Login RSA key only
with explicit opt-in, `start-dev`, a loopback Keycloak hostname, and the One Login integration URL.
It checks these conditions before loading credentials or calling the Admin API. Other configurations
skip without changes, including cloud configurations with an accidentally enabled opt-in.
Repeated runs preserve the existing component configuration when the key is unchanged.
It rejects conflicting providers at priority 200 or higher and validates the selected active RS256 key.
Developers calculate `ONELOGIN_LOCAL_DEV_SIGNING_EXPECTED_KID` once from the shared private key
and fill it alongside the key in the local, git-ignored `.env` file. The migration uses it to compare public
metadata without retrieving the stored private key. Update the key and expected ID together.
It checks base64/PEM structure, and Keycloak validates cryptographic material during import.
See [local One Login setup](https://github.com/UKGovernment-IDET/uk-esos-env-development/blob/master/ONE_LOGIN_LOCAL_SETUP.md)
for the one-time OpenSSL commands and the `.env` setup in the development-environment repository.

`14_assign_admin_api_scope_to_service_clients.sh` assigns the `kc-admin-api` client scope as a default scope
to the service-account clients that call the Admin REST API: `uk-esos-app-api` in the `uk-esos` realm and
`camunda-identity-service` in the `master` realm. Since Keycloak 26.8.2 the Admin API rejects tokens without
this scope. Each client gets the scope of its own realm, because the token audience comes from the issuing realm.
The script fails if the client or the scope is missing, and skips clients that already have the scope.

`15_fix_esos_browser_forms_execution_order.sh` keeps the executions of the `ESOSBrowser forms` subflow in this order:
username/password form, conditional OTP subflow, user session count limiter. On Keycloak 26.x an execution update
without a `priority` resets the priority to 0 and moves the execution first, which broke this order.
Scripts that update an execution must send its current priority.


##common
Contains scripts and functions used commonly.

#How to maintain scripts
For one-time changes to keycloak configuration, a new script should be added in the changelog folder.
New changelog script should be added to the changelogScripts array declared in the 'migrate_keycloak.sh' script , in order to be executed when upgrade keycloak configuration.
Moreover in the end of the new changelog script call the addUserToChangeLogRealmaddUserToChangeLogRealm common function (see common folder) in order to track changelog execution.

For configuration that must be enforced on every restart, add an idempotent script in the updatelog folder
and register it in the `updatelogScripts` array in `migrate_keycloak.sh`. Do not record a changelog execution marker.

## Signing-key verification

With Bash, curl, jq, and base64 available, from the repository root:

```sh
./uk-esos-keycloak-migrate/tests/test-local-onelogin-signing-key.sh
```

The migration tests use stubbed HTTP calls to verify activation guards, input checks,
idempotency, key replacement, priority conflicts, and sanitized errors.
They require no Docker, OpenSSL, Python, or real One Login credentials.
No new OpenSSL CLI or Python dependency is added to the application image.
If migrating to the Java runner, preserve the script's activation checks, idempotency, and tests.
