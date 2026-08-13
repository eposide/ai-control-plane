import apiClient from './apiClient';

export interface AuthResponse {
  token: string;
  username: string;
  role: string;
  expiresIn: number;
}

export const login = (username: string, password: string): Promise<AuthResponse> =>
  apiClient
    .post<AuthResponse>('/api/v1/auth/login', { username, password })
    .then((res) => res.data);
