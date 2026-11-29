export interface UpdateUserProfileRequest {
  newName?: string;
  newEmail?: string;
  currentPassword?: string;
}

export interface UpdateUserPasswordRequest {
  currentPassword: string;
  newPassword: string;
}

export interface DeleteAccountRequest {
  password: string;
}
