import requests
import os

kc_port = os.environ.get('KC_HTTP_PORT', '8080')
base_url = "http://localhost:{}/auth".format(kc_port)
esos_realm_name = "uk-esos"
admin_realm_name= "master"
esos_browser_flow = "ESOSBrowser"
one_login_idp_alias = "govuk-one-login"

admin_username = os.environ['KEYCLOAK_ADMIN']
admin_password = os.environ['KEYCLOAK_ADMIN_PASSWORD']

def create_common_headers(access_token):
    return {
        'Content-Type': 'application/json',
        'Authorization': f'Bearer {access_token}'
    }

def get_admin_access_token():
    url = f"{base_url}/realms/{admin_realm_name}/protocol/openid-connect/token"
    data = {
        'grant_type': 'password',
        'client_id': 'admin-cli',
        'username': admin_username,
        'password': admin_password
    }

    response = requests.post(url, data=data)
    response.raise_for_status()

    return response.json()['access_token']

def add_script_to_changelog(script_name):
    url = f"{base_url}/admin/realms/changelog/users"
    payload = {
        "username": script_name,
        "enabled": False
    }
    headers = create_common_headers(get_admin_access_token())
    response = requests.post(url, headers=headers, json=payload)
    response.raise_for_status()
    print("Script {} added to changelog.".format(script_name))

def update_realm(realm_name, data):
    url = f"{base_url}/admin/realms/{realm_name}"
    headers = create_common_headers(get_admin_access_token())
    response = requests.put(url, headers=headers, json=data)
    response.raise_for_status()

def get_user_profile_for_realm(realm_name):
    url = f"{base_url}/admin/realms/{realm_name}/users/profile"
    headers = create_common_headers(get_admin_access_token())
    response = requests.get(url, headers=headers)
    response.raise_for_status()

    return response.json()

def update_user_profile_for_realm(realm_name, profile):
    url = f"{base_url}/admin/realms/{realm_name}/users/profile"
    headers = create_common_headers(get_admin_access_token())
    response = requests.put(url, headers=headers, json=profile)
    response.raise_for_status()

def get_executions_for_flow(flow_id):
    url = f"{base_url}/admin/realms/{esos_realm_name}/authentication/flows/{flow_id}/executions"
    headers = create_common_headers(get_admin_access_token())
    response = requests.get(url, headers=headers)
    response.raise_for_status()

    return response.json()

def get_execution_for_flow_by_key_value(flow_id, key, value):
    url = f"{base_url}/admin/realms/{esos_realm_name}/authentication/flows/{flow_id}/executions"
    headers = create_common_headers(get_admin_access_token())
    response = requests.get(url, headers=headers)
    response.raise_for_status()

    try:
        return list(filter(lambda x: x.get(key) == value, response.json()))[0]
    except Exception:
        return { key: value }

def set_requirement_for_execution(flow_id, execution_id, priority, requirement):
    url = f"{base_url}/admin/realms/{esos_realm_name}/authentication/flows/{flow_id}/executions"
    headers = create_common_headers(get_admin_access_token())
    data = {
        'id': execution_id,
        'requirement': requirement,
        'priority': priority
    }
    response = requests.put(url, headers=headers, json=data)
    response.raise_for_status()

    print("Updated execution: ", execution_id, "with requirement: ", requirement)

def get_required_actions(registered=True):
    prefix = "" if registered else "unregistered-"
    url = f"{base_url}/admin/realms/{esos_realm_name}/authentication/{prefix}required-actions"
    headers = create_common_headers(get_admin_access_token())
    response = requests.get(url, headers=headers)
    response.raise_for_status()

    return response.json()

def register_required_action(required_action):
    url = f"{base_url}/admin/realms/{esos_realm_name}/authentication/register-required-action"
    headers = create_common_headers(get_admin_access_token())
    response = requests.post(url, headers=headers, json=required_action)
    response.raise_for_status()

def update_required_action(updated_required_action):
    url = f"{base_url}/admin/realms/{esos_realm_name}/authentication/required-actions/{updated_required_action['alias']}"
    headers = create_common_headers(get_admin_access_token())
    response = requests.put(url, headers=headers, json=updated_required_action)
    response.raise_for_status()

def get_identity_provider_for_realm(realm_name, idp_alias):
    url = f"{base_url}/admin/realms/{esos_realm_name}/identity-provider/instances/{idp_alias}"
    headers = create_common_headers(get_admin_access_token())
    response = requests.get(url, headers=headers)
    response.raise_for_status()

    return response.json()

def update_identity_provider_for_realm(realm_name, idp_alias, updated_idp):
    url = f"{base_url}/admin/realms/{realm_name}/identity-provider/instances/{idp_alias}"
    headers = create_common_headers(get_admin_access_token())
    response = requests.put(url, headers=headers, json=updated_idp)
    response.raise_for_status()

def get_client_for_realm(realm_name, client_id):
    url = f"{base_url}/admin/realms/{realm_name}/clients"
    headers = create_common_headers(get_admin_access_token())
    response = requests.get(url, headers=headers)
    response.raise_for_status()

    client = list(filter(lambda x: x.get('clientId') == client_id, response.json()))
    return client[0] if client else None

def update_client_for_realm(realm_name, client_id, updated_client):
    url = f"{base_url}/admin/realms/{realm_name}/clients/{client_id}"
    headers = create_common_headers(get_admin_access_token())
    response = requests.put(url, headers=headers, json=updated_client)
    response.raise_for_status()

def get_client_policy_profiles_for_realm(realm_name):
    url = f"{base_url}/admin/realms/{realm_name}/client-policies/profiles"
    headers = create_common_headers(get_admin_access_token())
    params = {'include-global-profiles': 'true'}
    response = requests.get(url, headers=headers, params=params)
    response.raise_for_status()

    return response.json()

def update_client_policy_profiles_for_realm(realm_name, profiles):
    url = f"{base_url}/admin/realms/{realm_name}/client-policies/profiles"
    headers = create_common_headers(get_admin_access_token())
    response = requests.put(url, headers=headers, json=profiles)
    response.raise_for_status()

def get_client_policies_for_realm(realm_name):
    url = f"{base_url}/admin/realms/{realm_name}/client-policies/policies"
    headers = create_common_headers(get_admin_access_token())
    response = requests.get(url, headers=headers)
    response.raise_for_status()

    return response.json()

def update_client_policies_for_realm(realm_name, policies):
    url = f"{base_url}/admin/realms/{realm_name}/client-policies/policies"
    headers = create_common_headers(get_admin_access_token())
    response = requests.put(url, headers=headers, json=policies)
    response.raise_for_status()

def get_client_scope_by_name(realm_name, scope_name):
    url = f"{base_url}/admin/realms/{realm_name}/client-scopes"
    headers = create_common_headers(get_admin_access_token())
    response = requests.get(url, headers=headers)
    response.raise_for_status()

    scope = list(filter(lambda x: x.get('name') == scope_name, response.json()))
    return scope[0] if scope else None

def get_default_client_scopes_for_client(realm_name, client_uuid):
    url = f"{base_url}/admin/realms/{realm_name}/clients/{client_uuid}/default-client-scopes"
    headers = create_common_headers(get_admin_access_token())
    response = requests.get(url, headers=headers)
    response.raise_for_status()

    return response.json()

def add_default_client_scope_to_client(realm_name, client_uuid, scope_id):
    url = f"{base_url}/admin/realms/{realm_name}/clients/{client_uuid}/default-client-scopes/{scope_id}"
    headers = create_common_headers(get_admin_access_token())
    response = requests.put(url, headers=headers)
    response.raise_for_status()
