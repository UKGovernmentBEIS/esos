#!/bin/bash

#This script updates user session limits execution configuration of ESOSBrowser authentication flow.

SCRIPT_NAME=$(basename -- "$0")

set -e

#Variables Declaration
UPDATE_REALM_URL="$BASE_URL/admin/realms/"

#Get Keyclok Admin Access Token using method from imported functions script
KEYCLOAK_ADMIN_ACCESS_TOKEN=$(getKeycloakAdminAccessToken)

#Get ESOS Browser user session limits execution id
GET_ESOS_BROWSER_EXECUTIONS=$(curl -s -L -X GET "$UPDATE_REALM_URL$UK_ESOS_REALM_NAME"/authentication/flows/"$ESOS_BROWSER"/executions \
-H 'Content-Type: application/json' \
-H "Authorization: Bearer $KEYCLOAK_ADMIN_ACCESS_TOKEN")

USER_SESSION_LIMITS=$(echo "$GET_ESOS_BROWSER_EXECUTIONS" | jq -c 'first(.[] | select(.providerId=="user-session-limits")) // empty')

if [ -z "$USER_SESSION_LIMITS" ]
then
	#In case of error, print the error and exit in order to avoid successfully logging the script execution
	echo " Realm $UK_ESOS_REALM_NAME updated failed. User session count limiter not found in $ESOS_BROWSER flow"
	exit;
fi

#Update user session limits execution. The current priority is sent, because Keycloak resets a missing priority to 0
#and moves the execution first. Keycloak returns an empty body on success.
CONFIGURE_SESSION_LIMITS_EXECUTION=$(curl -s -L -X PUT "$UPDATE_REALM_URL$UK_ESOS_REALM_NAME"/authentication/flows/"$ESOS_BROWSER"/executions \
-H 'Content-Type: application/json' \
-H "Authorization: Bearer $KEYCLOAK_ADMIN_ACCESS_TOKEN" \
--data-raw "$(echo "$USER_SESSION_LIMITS" | jq -c '{id, requirement: "REQUIRED", priority}')")

if [ -z "$CONFIGURE_SESSION_LIMITS_EXECUTION" ]
then
	echo " Realm $UK_ESOS_REALM_NAME updated successfully"
else
	#In case of error, print the error and exit in order to avoid successfully logging the script execution
	echo " Realm $UK_ESOS_REALM_NAME updated failed. Reason: $CONFIGURE_SESSION_LIMITS_EXECUTION"
	exit;
fi

#Add script name as user to changelog realm for tracking purposes
ADD_SCRIPT_TO_CHANGELOG=$(addUserToChangeLogRealm "$SCRIPT_NAME")

if [ -z "$ADD_SCRIPT_TO_CHANGELOG" ]
then
	echo " Script $SCRIPT_NAME added to changelog"
else
	echo " Script $SCRIPT_NAME was not to added to changelog. Reason: $ADD_SCRIPT_TO_CHANGELOG"
fi
