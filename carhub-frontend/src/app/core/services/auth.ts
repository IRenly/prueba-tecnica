import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class Auth {
  private readonly baseUrl = `${environment.apiBaseUrl}/auth`;

  constructor(private http: HttpClient) {}

  login(payload: { email: string; password: string }) {
    return this.http.post<{ token: string }>(`${this.baseUrl}/login`, payload);
  }

  register(payload: { email: string; password: string; fullName: string }) {
    return this.http.post<void>(`${this.baseUrl}/register`, payload);
  }

  refresh() {
    return this.http.post<{ token: string }>(`${this.baseUrl}/refresh`, {}, { withCredentials: true });
  }

  logout() {
    return this.http.post<void>(`${this.baseUrl}/logout`, {}, { withCredentials: true });
  }
}
