import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { API_BASE_PATH } from '../config/api.config';
import { AuthSessionService } from '../services/auth-session.service';

export const bearerTokenInterceptor: HttpInterceptorFn = (request, next) => {
  const token = inject(AuthSessionService).token();
  const loginUrl = `${API_BASE_PATH}/auth/login`;
  const apiRequest = request.url.startsWith(`${API_BASE_PATH}/`);

  if (!token || !apiRequest || request.url === loginUrl) {
    return next(request);
  }

  return next(
    request.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`,
      },
    }),
  );
};
