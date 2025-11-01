import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { TokenStorage } from '../services/token-storage';

export const authGuard: CanActivateFn = (_route, state) => {
  const token = TokenStorage.getToken();
  if (token && token.trim().length > 0) {
    return true;
  }
  inject(Router).navigate(['/auth/login'], { queryParams: { returnUrl: state.url } });
  return false;
};


