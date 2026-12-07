#!/usr/bin/python3

# Keeps the executions of the "ESOSBrowser forms" subflow in this order:
# username/password form, conditional OTP subflow, user session count limiter.
# Keycloak 26.x resets the priority of an execution to 0 when an update omits it, which reordered these executions.
# The OTP step and the session limiter need the user that the username/password form identifies.

import os
import sys

sys.path.append(os.path.join(os.path.dirname(__file__), '..', 'common'))

import common

flow = common.esos_browser_flow
conditional_otp_names = (f"{flow} Browser - Conditional OTP", f"{flow} Browser - Conditional 2FA")

expected_order = [
    ("Username Password Form", lambda e: e.get('providerId') == 'auth-username-password-form', 10),
    ("Conditional OTP subflow", lambda e: e.get('displayName') in conditional_otp_names, 20),
    ("User session count limiter", lambda e: e.get('providerId') == 'user-session-limits', 30),
]

executions = common.get_executions_for_flow(flow)

for name, matches, priority in expected_order:
    execution = next((e for e in executions if matches(e)), None)
    if execution is None:
        print(f"{name} not found in flow {flow}, skipping")
        continue
    if execution.get('priority') == priority:
        print(f"{name} already has priority {priority}")
        continue
    common.set_requirement_for_execution(flow_id=flow, execution_id=execution['id'], priority=priority,
                                         requirement=execution['requirement'])
    print(f"{name} priority set to {priority}")
