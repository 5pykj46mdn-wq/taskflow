import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  // Connexion et inscription : pas besoin de badge
  if (request.url.startsWith('/api/auth/')) {
    return next(request);
  }

  const token = auth.getToken();
  if (token) {
    request = request.clone({
      setHeaders: { Authorization: `Bearer ${token}` }
    });
  }

  return next(request).pipe(
    tap({
      error: (err) => {
        // 401 = badge refusé ou périmé : on retourne à la connexion
        if (err.status === 401) {
          auth.logout();
          router.navigate(['/login']);
        }
      }
    })
  );
};