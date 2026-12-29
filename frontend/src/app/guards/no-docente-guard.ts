import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth-service';

export const noDocenteGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (!authService.esDocente()) {
    return true;
  }

  router.navigate(['/alumno/dashboard']);
  return false;
};
