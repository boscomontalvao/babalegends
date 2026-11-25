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
