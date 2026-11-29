export interface User {
  id: string;
  name: string;
  email: string;
  picture: string | null;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
}
