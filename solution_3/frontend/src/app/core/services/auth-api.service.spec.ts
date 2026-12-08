import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { bearerTokenInterceptor } from '../interceptors/bearer-token.interceptor';
import { LoginResponse } from '../models/auth.model';
import { AuthApiService } from './auth-api.service';
import { AuthSessionService } from './auth-session.service';

describe('AuthApiService', () => {
  let service: AuthApiService;
  let session: AuthSessionService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([bearerTokenInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    service = TestBed.inject(AuthApiService);
    session = TestBed.inject(AuthSessionService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('logs in and stores the access token', () => {
    const response: LoginResponse = {
      accessToken: 'test-token',
      tokenType: 'Bearer',
      expiresIn: 3600,
      username: 'demo',
    };
    let actual: LoginResponse | undefined;

    service.login({ username: 'demo', password: 'Demo123!' }).subscribe((result) => {
      actual = result;
    });

    const request = httpMock.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush(response);

    expect(actual).toEqual(response);
    expect(session.token()).toBe('test-token');
  });

  it('clears the access token on logout', () => {
    session.setToken('test-token');

    service.logout();

    expect(session.token()).toBeNull();
    expect(localStorage.getItem('patientRecord.accessToken')).toBeNull();
  });
});
