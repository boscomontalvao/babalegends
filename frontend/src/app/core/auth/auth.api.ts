import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { map, Observable } from 'rxjs';

import { ApiError } from 'app/core/http/api-error';
import { LoginRequest, RegisterRequest, User } from 'app/core/auth/user.model';

@Service()
export class AuthApi {
  private readonly BEARER_PREFIX = 'Bearer ';

  private readonly http = inject(HttpClient);

  public login(credentials: LoginRequest): Observable<string> {
    return this.http
      .post('/auth/login', credentials, { observe: 'response', responseType: 'text' })
      .pipe(
        map((response) => {
          const authHeader = response.headers.get('Authorization');
          if (!authHeader?.startsWith(this.BEARER_PREFIX)) {
            throw new ApiError(0, 'O servidor não devolveu o token de acesso.');
          }
          return authHeader.slice(this.BEARER_PREFIX.length);
        }),
      );
  }

  public register(payload: RegisterRequest): Observable<User> {
    return this.http.post<User>('/auth/register', payload);
  }

  public getCurrentUser(): Observable<User> {
    return this.http.get<User>('/users/me');
  }
}
