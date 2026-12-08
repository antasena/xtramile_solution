import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AuthSessionService } from '../../../core/services/auth-session.service';
import { Login } from './login';

@Component({ template: '' })
class PatientsDestination {}

describe('Login', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    localStorage.clear();
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([{ path: 'patients', component: PatientsDestination }]),
      ],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('submits credentials, stores the token, and navigates to patients', async () => {
    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();
    const element = fixture.nativeElement as HTMLElement;

    const username = element.querySelector<HTMLInputElement>('#username');
    const password = element.querySelector<HTMLInputElement>('#password');
    username!.value = 'demo';
    username!.dispatchEvent(new Event('input'));
    password!.value = 'Demo123!';
    password!.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    element.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();

    const request = httpMock.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ username: 'demo', password: 'Demo123!' });
    request.flush({
      accessToken: 'test-token',
      tokenType: 'Bearer',
      expiresIn: 3600,
      username: 'demo',
    });

    await fixture.whenStable();

    expect(TestBed.inject(AuthSessionService).token()).toBe('test-token');
    expect(TestBed.inject(Router).url).toBe('/patients');
  });

  it('does not submit when required fields are missing', () => {
    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();
    const element = fixture.nativeElement as HTMLElement;

    element.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
    fixture.detectChanges();

    httpMock.expectNone('/api/auth/login');
    expect(element.textContent).toContain('Username is required.');
    expect(element.textContent).toContain('Password is required.');
  });
});
