import { HttpErrorResponse } from '@angular/common/http';

export class ApiError extends Error {
  public constructor(
    public readonly status: number,
    message: string,
    public readonly fieldErrors: Readonly<Record<string, string>> = {},
  ) {
    super(message);
    this.name = 'ApiError';
  }

  /** The request never reached the backend (offline, refused connection, timeout). */
  public get isNetworkError(): boolean {
    return this.status === 0;
  }
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
}

function readFieldErrors(value: unknown): Record<string, string> {
  const fieldErrors: Record<string, string> = {};
  if (isRecord(value)) {
    for (const [field, message] of Object.entries(value)) {
      if (typeof message === 'string') {
        fieldErrors[field] = message;
      }
    }
  }
  return fieldErrors;
}

function getFallbackErrorMessage(status: number): string {
  switch (status) {
    case 0:
      return 'Não foi possível conectar ao servidor. Verifique sua conexão.';
    case 400:
      return 'Os dados enviados são inválidos.';
    case 401:
      return 'Sua sessão expirou. Entre novamente.';
    case 403:
      return 'Você não tem permissão para fazer isso.';
    case 404:
      return 'Não encontrado.';
    case 409:
      return 'A operação conflita com o estado atual.';
    default:
      return 'Algo deu errado. Tente novamente em instantes.';
  }
}

/** Converts whatever a failed request threw into an `ApiError`. */
export function toApiError(error: unknown): ApiError {
  if (error instanceof ApiError) {
    return error;
  }
  if (error instanceof HttpErrorResponse) {
    const errorBody = isRecord(error.error) ? error.error : {};
    const errorDetail =
      typeof errorBody['detail'] === 'string' && errorBody['detail']
        ? errorBody['detail']
        : undefined;
    // The backend message is shown as it is for state conflicts (409). For 403 and 404 it is never
    // used, so the UI cannot hint that a resource exists.
    const useBackendMessage = error.status === 409 || error.status === 400;
    return new ApiError(
      error.status,
      useBackendMessage && errorDetail ? errorDetail : getFallbackErrorMessage(error.status),
      readFieldErrors(errorBody['errors']),
    );
  }
  return new ApiError(0, error instanceof Error ? error.message : getFallbackErrorMessage(-1));
}
