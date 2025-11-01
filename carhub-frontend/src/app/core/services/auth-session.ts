import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { TokenStorage } from './token-storage';
import { JwtService, Role } from './jwt';

@Injectable({ providedIn: 'root' })
export class AuthSessionService {
  readonly isAuthenticated$ = new BehaviorSubject<boolean>(!!TokenStorage.getToken());
  readonly role$ = new BehaviorSubject<Role | null>(null);
  readonly isAdmin$ = new BehaviorSubject<boolean>(false);

  constructor(private jwtService: JwtService) {
    // Inicializar después de que el constructor haya inyectado jwtService
    const initialRole = this.getCurrentRole();
    this.role$.next(initialRole);
    this.isAdmin$.next(initialRole === Role.ADMIN);
    
    // Actualizar cuando cambie el token
    this.isAuthenticated$.subscribe(isAuth => {
      if (isAuth) {
        this.updateRole();
      } else {
        this.role$.next(null);
        this.isAdmin$.next(false);
      }
    });
  }

  setAuthenticated(token: string) {
    TokenStorage.setToken(token);
    this.isAuthenticated$.next(true);
    this.updateRole();
  }

  clear() {
    TokenStorage.clear();
    this.isAuthenticated$.next(false);
    this.role$.next(null);
    this.isAdmin$.next(false);
  }

  private updateRole() {
    const token = TokenStorage.getToken();
    const role = this.jwtService.getRole(token);
    this.role$.next(role);
    this.isAdmin$.next(role === Role.ADMIN);
  }

  private getCurrentRole(): Role | null {
    const token = TokenStorage.getToken();
    return this.jwtService.getRole(token);
  }

  private checkIfAdmin(): boolean {
    return this.getCurrentRole() === Role.ADMIN;
  }

  get currentRole(): Role | null {
    return this.role$.value;
  }

  get isCurrentUserAdmin(): boolean {
    return this.isAdmin$.value;
  }
}
