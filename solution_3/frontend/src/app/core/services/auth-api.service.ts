import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { API_BASE_PATH } from '../config/api.config';
import { LoginRequest, LoginResponse } from '../models/auth.model';
import { AuthSessionService } from './auth-session.service';

@Injectable({ providedIn: 'root' })
export class AuthApiService {
  private readonly http = inject(HttpClient);
  private readonly session = inject(AuthSessionService);

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${API_BASE_PATH}/auth/login`, request)
      .pipe(tap((response) => this.session.setToken(response.accessToken)));
  }

  logout(): void {
    this.session.clear();
  }
}
