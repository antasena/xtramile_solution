import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AuthSessionService {
  private readonly storageKey = 'patientRecord.accessToken';
  private readonly tokenState = signal<string | null>(this.readToken());

  readonly token = this.tokenState.asReadonly();

  setToken(token: string): void {
    localStorage.setItem(this.storageKey, token);
    this.tokenState.set(token);
  }

  clear(): void {
    localStorage.removeItem(this.storageKey);
    this.tokenState.set(null);
  }

  private readToken(): string | null {
    return localStorage.getItem(this.storageKey);
  }
}
