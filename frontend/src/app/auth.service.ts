import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, finalize, of, tap } from 'rxjs';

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

  restoreSession(): Observable<User | null> {
    const sessionId = localStorage.getItem('bankmind-session');
    if (!sessionId) {
      return of(null);
    }
    const headers = new HttpHeaders({ 'X-Session-Id': sessionId });
    return this.http.get<User>(`${this.apiUrl}/me`, { headers }).pipe(
      tap(user => this.user.set(user)),
      finalize(() => {
        if (!this.user()) {
          localStorage.removeItem('bankmind-session');
        }
      })
    );
  }

  logout(): Observable<void> {
    const sessionId = localStorage.getItem('bankmind-session');
    if (!sessionId) {
      this.clearSession();
      return of(void 0);
    }

    const headers = new HttpHeaders({ 'X-Session-Id': sessionId });
    return this.http.post<void>(`${this.apiUrl}/logout`, {}, { headers }).pipe(
      tap(() => this.clearSession())
    );
  }

  private clearSession(): void {
    localStorage.removeItem('bankmind-session');
    this.user.set(null);
  }
}
