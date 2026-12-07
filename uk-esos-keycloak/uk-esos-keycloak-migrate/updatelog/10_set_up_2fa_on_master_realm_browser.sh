#!/bin/bash

#This script enables OTP for master realm browser authentication flow.

SCRIPT_NAME=$(basename -- "$0")

set -e

#Variables Declaration
UPDATE_REALM_URL="$BASE_URL/admin/realms/"

#Get Keycloak Admin Access Token using method from imported functions script
KEYCLOAK_ADMIN_ACCESS_TOKEN=$(getKeycloakAdminAccessToken)

#Get list of browser executions
GET_BROWSER_EXECUTIONS=$(curl -s -L -X GET "${UPDATE_REALM_URL}"master/authentication/flows/browser/executions \
-H 'Content-Type: application/json' \
-H "Authorization: Bearer $KEYCLOAK_ADMIN_ACCESS_TOKEN")

#Find browser flow and mark it as required/disabled according to env var
declare REQUIREMENT
if [[ -n "$MASTER_REALM_BROWSER_REQUIRE_OTP" ]] && [[ "$MASTER_REALM_BROWSER_REQUIRE_OTP" == "true" ]]; then
  REQUIREMENT="REQUIRED"
else
  REQUIREMENT="DISABLED"
fi
#Realms created on Keycloak 26.1 name the subflow "Browser - Conditional OTP", realms created on 26.8 "Browser - Conditional 2FA"
BROWSER_CONDITIONAL_OTP=$(echo "$GET_BROWSER_EXECUTIONS" | jq -r '.[] | select(.displayName=="Browser - Conditional OTP" or .displayName=="Browser - Conditional 2FA") | .requirement = "'$REQUIREMENT'"')

#Update conditional OTP browser flow execution
UPDATE_BROWSER_EXECUTION=$(curl -s -L -X PUT "${UPDATE_REALM_URL}"master/authentication/flows/browser/executions \
-H 'Content-Type: application/json' \
-H "Authorization: Bearer $KEYCLOAK_ADMIN_ACCESS_TOKEN" \
--data-raw "$BROWSER_CONDITIONAL_OTP")

if [ -n "$UPDATE_BROWSER_EXECUTION" ]
then
  #In case of error, print the error and exit in order to avoid successfully logging the script execution
  echo "Realm master updated failed"
  exit;
fi

#The 26.8 subflow makes the OTP Form ALTERNATIVE. With the subflow REQUIRED, admins without OTP would then fail to log in
#instead of being asked to set it up, so the OTP Form is made REQUIRED as in the 26.1 subflow.
if [[ "$REQUIREMENT" == "REQUIRED" ]]; then
  OTP_FORM=$(echo "$GET_BROWSER_EXECUTIONS" | jq -c 'first(.[] | select(.providerId=="auth-otp-form" and .requirement!="REQUIRED")) // empty | .requirement = "REQUIRED"')

  if [ -n "$OTP_FORM" ]; then
    UPDATE_OTP_FORM_EXECUTION=$(curl -s -L -X PUT "${UPDATE_REALM_URL}"master/authentication/flows/browser/executions \
    -H 'Content-Type: application/json' \
    -H "Authorization: Bearer $KEYCLOAK_ADMIN_ACCESS_TOKEN" \
    --data-raw "$OTP_FORM")

    if [ -n "$UPDATE_OTP_FORM_EXECUTION" ]; then
      echo "Realm master updated failed. Reason: $UPDATE_OTP_FORM_EXECUTION"
      exit;
    fi
  fi
fi

echo "Realm master updated successfully"
