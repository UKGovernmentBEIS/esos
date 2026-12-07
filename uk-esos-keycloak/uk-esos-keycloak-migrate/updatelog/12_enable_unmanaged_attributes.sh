#!/usr/bin/python3

import os
import sys

sys.path.append(os.path.join(os.path.dirname(__file__), '..', 'common'))

import common

profile = common.get_user_profile_for_realm(common.esos_realm_name)
if not isinstance(profile, dict):
    raise ValueError("Expected a user-profile configuration object")

if profile.get('unmanagedAttributePolicy') == 'ENABLED':
    print(f"Unmanaged attributes already enabled for realm {common.esos_realm_name}")
else:
    profile['unmanagedAttributePolicy'] = 'ENABLED'
    common.update_user_profile_for_realm(common.esos_realm_name, profile)
    print(f"Unmanaged attributes enabled for realm {common.esos_realm_name}")
