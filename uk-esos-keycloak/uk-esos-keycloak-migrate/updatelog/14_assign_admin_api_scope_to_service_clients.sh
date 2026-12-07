#!/usr/bin/python3

# Since Keycloak 26.8.2 the Admin REST API rejects tokens without the kc-admin-api scope.
# The audience comes from the realm that issued the token, so each service-account client
# that calls the Admin API needs the kc-admin-api scope of its own realm as a default scope.

import os
import sys

sys.path.append(os.path.join(os.path.dirname(__file__), '..', 'common'))

import common

admin_api_scope_name = 'kc-admin-api'

service_clients = [
    (common.esos_realm_name, 'uk-esos-app-api'),
    (common.admin_realm_name, 'camunda-identity-service'),
]

for realm_name, client_id in service_clients:
    client = common.get_client_for_realm(realm_name, client_id)
    if client is None:
        raise ValueError(f"Client {client_id} not found in realm {realm_name}")

    scope = common.get_client_scope_by_name(realm_name, admin_api_scope_name)
    if scope is None:
        raise ValueError(f"Client scope {admin_api_scope_name} not found in realm {realm_name}")

    default_scopes = common.get_default_client_scopes_for_client(realm_name, client['id'])
    if any(s.get('id') == scope['id'] for s in default_scopes):
        print(f"Client scope {admin_api_scope_name} already assigned to {client_id} in realm {realm_name}")
    else:
        common.add_default_client_scope_to_client(realm_name, client['id'], scope['id'])
        print(f"Client scope {admin_api_scope_name} assigned to {client_id} in realm {realm_name}")
