#!/bin/bash

#This script updates conditional OTP execution of ESOSBrowser authentication flow.

SCRIPT_NAME=$(basename -- "$0")

set -e

#Variables Declaration
UPDATE_REALM_URL="$BASE_URL/admin/realms/"
ESOS_BROWSER_EXECUTIONS_URL="$UPDATE_REALM_URL$UK_ESOS_REALM_NAME/authentication/flows/$ESOS_BROWSER/executions"

#Get Keyclok Admin Access Token using method from imported functions script
KEYCLOAK_ADMIN_ACCESS_TOKEN=$(getKeycloakAdminAccessToken)

#Get ESOS Browser executions
GET_ESOS_BROWSER_EXECUTIONS=$(curl -s -L -X GET "$ESOS_BROWSER_EXECUTIONS_URL" \
-H 'Content-Type: application/json' \
-H "Authorization: Bearer $KEYCLOAK_ADMIN_ACCESS_TOKEN")

#Flows copied on Keycloak 26.1 name the subflow "Browser - Conditional OTP", flows copied on 26.8 "Browser - Conditional 2FA"
CONDITIONAL_OTP=$(echo "$GET_ESOS_BROWSER_EXECUTIONS" | jq -c 'first(.[] | select(.displayName=="'"$ESOS_BROWSER"' Browser - Conditional OTP" or .displayName=="'"$ESOS_BROWSER"' Browser - Conditional 2FA")) // empty')

#The 26.8 subflow makes the OTP Form ALTERNATIVE. Users without OTP would then fail to log in instead of being asked to set it up.
OTP_FORM=$(echo "$GET_ESOS_BROWSER_EXECUTIONS" | jq -c 'first(.[] | select(.providerId=="auth-otp-form")) // empty')

if [ -z "$CONDITIONAL_OTP" ] || [ -z "$OTP_FORM" ]
then
	#In case of error, print the error and exit in order to avoid successfully logging the script execution
	echo " Realm $UK_ESOS_REALM_NAME updated failed. Conditional OTP subflow or OTP Form not found in $ESOS_BROWSER flow"
	exit;
fi

#Set an execution to REQUIRED. The current priority is sent, because Keycloak resets a missing priority to 0 and moves the execution first.
setExecutionRequired(){
	curl -s -L -X PUT "$ESOS_BROWSER_EXECUTIONS_URL" \
	-H 'Content-Type: application/json' \
	-H "Authorization: Bearer $KEYCLOAK_ADMIN_ACCESS_TOKEN" \
	--data-raw "$(echo "$1" | jq -c '{id, requirement: "REQUIRED", priority}')"
}

#Update Conditional OTP execution and its OTP Form. Keycloak returns an empty body on success.
CONDITIONAL_OTP_EXECUTION=$(setExecutionRequired "$CONDITIONAL_OTP")
OTP_FORM_EXECUTION=$(setExecutionRequired "$OTP_FORM")

if [ -z "$CONDITIONAL_OTP_EXECUTION" ] && [ -z "$OTP_FORM_EXECUTION" ]
then
	echo " Realm $UK_ESOS_REALM_NAME updated successfully"
else
	#In case of error, print the error and exit in order to avoid successfully logging the script execution
	echo " Realm $UK_ESOS_REALM_NAME updated failed. Reason: $CONDITIONAL_OTP_EXECUTION $OTP_FORM_EXECUTION"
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
