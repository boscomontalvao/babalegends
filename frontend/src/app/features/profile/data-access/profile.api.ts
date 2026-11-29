import { HttpClient } from '@angular/common/http';
import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';

import { User } from 'app/core/auth/user.model';
import {
  DeleteAccountRequest,
  UpdateUserPasswordRequest,
  UpdateUserProfileRequest,
} from 'app/features/profile/data-access/profile.model';
import { PlayerCard } from 'app/shared/player-card/card.model';

@Service()
export class ProfileApi {
  private readonly http = inject(HttpClient);

  public updateUserProfile(request: UpdateUserProfileRequest): Observable<User> {
    return this.http.patch<User>('/users/me', request);
  }

  public updateUserPassword(request: UpdateUserPasswordRequest): Observable<void> {
    return this.http.patch<void>('/users/me/password', request);
  }

  public updateUserProfilePicture(imageFile: File): Observable<User> {
    const formData = new FormData();
    formData.append('image', imageFile);
    return this.http.put<User>('/users/me/picture', formData);
  }

  public getMyProfileCard(): Observable<PlayerCard> {
    return this.http.get<PlayerCard>('/users/me/card');
  }

  public updateMyCardPicture(imageFile: File): Observable<PlayerCard> {
    const formData = new FormData();
    formData.append('image', imageFile);
    return this.http.put<PlayerCard>('/users/me/card/picture', formData);
  }

  public removeMyCardPicture(): Observable<PlayerCard> {
    return this.http.delete<PlayerCard>('/users/me/card/picture');
  }

  public deleteMyAccount(request: DeleteAccountRequest): Observable<void> {
    return this.http.delete<void>('/users/me', { body: request });
  }
}
