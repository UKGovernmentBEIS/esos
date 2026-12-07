#!/bin/bash

CURRENT_PATH="$(dirname "$0")"
source "$CURRENT_PATH/migrations/migrate_keycloak_vars.sh"

/opt/keycloak/bin/kc.sh $STARTUP_COMMAND &
#Wait for the management readiness endpoint: it reports UP only once startup has finished,
#whereas the HTTP port opens earlier in start mode since Keycloak 26.8
until curl --output /dev/null --silent --fail "http://localhost:${KC_HTTP_MANAGEMENT_PORT:-9000}/auth/health/ready"; do
    sleep 3
done
/opt/keycloak/tools/migrations/migrate_keycloak.sh
sleep infinity
