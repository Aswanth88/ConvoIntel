export interface AuthUser {
  token: string;
  username: string;
  email: string;
  userId: number;
}

export const authStore = {
  getUser(): AuthUser | null {
    const user = localStorage.getItem('user');
    return user ? JSON.parse(user) : null;
  },

  setUser(user: AuthUser) {
    localStorage.setItem('user', JSON.stringify(user));
    localStorage.setItem('token', user.token);
  },

  logout() {
    localStorage.removeItem('user');
    localStorage.removeItem('token');
  },

  isAuthenticated(): boolean {
    return !!localStorage.getItem('token');
  },

  getToken(): string | null {
    return localStorage.getItem('token');
  },
};
