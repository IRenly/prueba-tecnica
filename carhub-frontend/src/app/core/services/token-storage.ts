export class TokenStorage {
  private static readonly KEY = 'token';

  static setToken(token: string) {
    sessionStorage.setItem(TokenStorage.KEY, token);
  }

  static getToken(): string | null {
    return sessionStorage.getItem(TokenStorage.KEY);
  }

  static clear() {
    sessionStorage.removeItem(TokenStorage.KEY);
  }
}


