import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { tap } from 'rxjs';

export interface User {
  id: string;
  username: string;
  displayName: string;
  role: string;
  department: string;
}

export interface LoginResponse {
  sessionId: string;
  user: User;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8081/api/v1/auth';
  readonly user = signal<User | null>(null);

  login(username: string, password: string) {
    return this.http.post<LoginResponse>(`${this.apiUrl}/login`, { username, password }).pipe(
      tap(response => {
        localStorage.setItem('bankmind-session', response.sessionId);
        this.user.set(response.user);
      })
    );
  }

  logout() {
    const sessionId = localStorage.getItem('bankmind-session');
    if (!sessionId) {
      this.user.set(null);
      return;
    }

    const headers = new HttpHeaders({ 'X-Session-Id': sessionId });
    this.http.post(`${this.apiUrl}/logout`, {}, { headers }).subscribe(() => {
      localStorage.removeItem('bankmind-session');
      this.user.set(null);
    });
  }
}
