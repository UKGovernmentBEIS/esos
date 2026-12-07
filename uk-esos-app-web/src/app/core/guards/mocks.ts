import { AuthService } from '@core/services/auth.service';
import { KeycloakEvent, KeycloakEventType } from 'keycloak-angular';
import Keycloak from 'keycloak-js';
import Mock = jest.Mock;
import { signal } from '@angular/core';

import { AuthoritiesService, TermsAndConditionsService, UsersService } from 'esos-api';

export const mockKeycloakEventSignal = signal<KeycloakEvent>({ type: KeycloakEventType.KeycloakAngularInit });

export const mockKeycloak: Partial<Keycloak> = {
  login: jest.fn(),
  logout: jest.fn(),
  isLoggedIn: jest.fn(),
  loadUserProfile: jest.fn(),
} as any;

export const mockAuthService: Record<keyof AuthService, Mock> = {
  checkUser: jest.fn(),
  login: jest.fn(),
  logout: jest.fn(),
  loadUser: jest.fn(),
  loadUserState: jest.fn(),
  loadUserProfile: jest.fn(),
  loadTerms: jest.fn(),
  loadIsLoggedIn: jest.fn(),
};

export const mockUsersService: Record<keyof UsersService, Mock> = {
  getCurrentUser: jest.fn(),
  registerUserLastLoginDomain: jest.fn(),
} as any;

export const mockAuthorityService: Record<keyof AuthoritiesService, Mock> = {
  getCurrentUserState: jest.fn(),
} as any;

export const mockTermsAndConditionsService: Record<keyof TermsAndConditionsService, Mock> = {
  getLatestTerms: jest.fn(),
} as any;
