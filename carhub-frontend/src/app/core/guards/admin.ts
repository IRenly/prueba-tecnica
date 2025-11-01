import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthSessionService } from '../services/auth-session';

export const adminGuard: CanActivateFn = () => {
  const authSession = inject(AuthSessionService);
  const router = inject(Router);

  if (authSession.isCurrentUserAdmin) {
    return true;
  }

  // Redirigir al dashboard si no es admin
  router.navigate(['/dashboard']);
  return false;
};

