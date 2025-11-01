import { Injectable } from '@angular/core';

export enum Role {
  USER = 'USER',
  ADMIN = 'ADMIN'
}

@Injectable({
  providedIn: 'root'
})
export class JwtService {
  private static readonly TOKEN_KEY = 'token';

  /**
   * Decodifica el payload del JWT sin validación
   * Solo para obtener información del token
   */
  decodeToken(token: string): any {
    try {
      const base64Url = token.split('.')[1];
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      const jsonPayload = decodeURIComponent(
        atob(base64)
          .split('')
          .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
          .join('')
      );
      return JSON.parse(jsonPayload);
    } catch (e) {
      return null;
    }
  }

  /**
   * Obtiene el rol del usuario desde el token
   */
  getRole(token: string | null): Role | null {
    if (!token) return null;
    const decoded = this.decodeToken(token);
    if (!decoded || !decoded.role) return null;
    return decoded.role as Role;
  }

  /**
   * Obtiene el ID del usuario desde el token
   */
  getUserId(token: string | null): number | null {
    if (!token) return null;
    const decoded = this.decodeToken(token);
    if (!decoded || !decoded.uid) return null;
    return parseInt(decoded.uid, 10);
  }

  /**
   * Verifica si el usuario es admin
   */
  isAdmin(token: string | null): boolean {
    return this.getRole(token) === Role.ADMIN;
  }
}

