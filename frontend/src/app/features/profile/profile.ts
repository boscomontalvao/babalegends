import {
  Component,
  computed,
  DestroyRef,
  inject,
  linkedSignal,
  signal,
  viewChild,
} from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { form, FormField, submit, validate } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';

import { CurrentUserStore } from 'app/core/auth/current-user.store';
import { SessionStore } from 'app/core/auth/session.store';
import { User } from 'app/core/auth/user.model';
import { toApiError } from 'app/core/http/api-error';
import { ChangeEmailDialog } from 'app/features/profile/components/change-email-dialog';
import { ChangePasswordDialog } from 'app/features/profile/components/change-password-dialog';
import { DeleteAccountDialog } from 'app/features/profile/components/delete-account-dialog';
import { ProfileApi } from 'app/features/profile/data-access/profile.api';
import { Icon } from 'app/shared/icon/icon';
import { PlayerCard } from 'app/shared/player-card/player-card';
import { getNameInitials } from 'app/shared/utils/initials';

interface ProfileToast {
  tone: 'success' | 'error';
  message: string;
}

@Component({
  selector: 'app-profile',
  imports: [
    ChangeEmailDialog,
    ChangePasswordDialog,
    DeleteAccountDialog,
    FormField,
    Icon,
    PlayerCard,
  ],
  templateUrl: './profile.html',
})
export class Profile {
  private readonly NAME_MAX_LENGTH = 150;
  private readonly TOAST_DURATION_MS = 5_000;
  private readonly INVALID_IMAGE_MESSAGE =
    'Imagem inválida. Envie um arquivo de imagem dentro do limite de tamanho.';

  private readonly currentUserStore = inject(CurrentUserStore);
  private readonly profileApi = inject(ProfileApi);
  private readonly sessionStore = inject(SessionStore);
  private readonly destroyRef = inject(DestroyRef);

  private readonly changeEmailDialog = viewChild(ChangeEmailDialog);
  private readonly changePasswordDialog = viewChild(ChangePasswordDialog);
  private readonly deleteAccountDialog = viewChild(DeleteAccountDialog);

  private toastTimerId: ReturnType<typeof setTimeout> | null = null;

  private readonly profileCardResource = rxResource({
    params: this.sessionStore.token,
    stream: () => this.profileApi.getMyProfileCard(),
  });

  protected readonly user = this.currentUserStore.user;
  protected readonly card = computed(() =>
    this.profileCardResource.hasValue() ? this.profileCardResource.value() : undefined,
  );

  protected readonly isLoading = computed(
    () =>
      this.currentUserStore.isLoading() ||
      (!this.profileCardResource.hasValue() && this.profileCardResource.isLoading()),
  );

  protected readonly hasLoadError = computed(
    () =>
      (!this.user() && Boolean(this.currentUserStore.error())) ||
      (!this.card() && Boolean(this.profileCardResource.error())),
  );

  protected readonly userInitials = computed(() => getNameInitials(this.user()?.name ?? ''));

  protected readonly hasCustomCardPicture = computed(() => {
    const cardPictureUrl = this.card()?.pictureUrl ?? null;
    const profilePictureUrl = this.user()?.picture ?? null;
    return cardPictureUrl !== null && cardPictureUrl !== profilePictureUrl;
  });

  protected readonly accountFormModel = linkedSignal(() => ({
    name: this.user()?.name ?? '',
  }));

  private readonly serverNameError = linkedSignal({
    source: this.accountFormModel,
    computation: () => '',
  });

  protected readonly accountForm = form(this.accountFormModel, (path) => {
    validate(path.name, ({ value }) => {
      const trimmedName = value().trim();
      if (trimmedName.length === 0) {
        return { kind: 'required', message: 'Informe seu nome.' };
      }
      if (trimmedName.length > this.NAME_MAX_LENGTH) {
        return {
          kind: 'maxLength',
          message: `O nome pode ter no máximo ${this.NAME_MAX_LENGTH} caracteres.`,
        };
      }
      return undefined;
    });
  });

  protected readonly nameErrorMessage = computed(() => {
    const serverError = this.serverNameError();
    if (serverError) {
      return serverError;
    }
    const nameField = this.accountForm.name();
    return nameField.touched() && nameField.invalid()
      ? (nameField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly canDiscardName = computed(() => {
    const activeUser = this.user();
    return (
      Boolean(activeUser) &&
      this.accountFormModel().name !== activeUser!.name &&
      !this.accountForm().submitting()
    );
  });

  protected readonly canSaveName = computed(() => {
    const activeUser = this.user();
    if (!activeUser) {
      return false;
    }
    const trimmedName = this.accountFormModel().name.trim();
    return (
      trimmedName.length > 0 &&
      trimmedName !== activeUser.name &&
      this.accountForm().valid() &&
      !this.accountForm().submitting()
    );
  });

  protected readonly isUpdatingProfilePicture = signal(false);
  protected readonly profilePictureErrorMessage = signal('');

  protected readonly isUploadingCardPicture = signal(false);
  protected readonly isRemovingCardPicture = signal(false);
  protected readonly cardPictureErrorMessage = signal('');

  protected readonly toast = signal<ProfileToast | null>(null);

  public constructor() {
    this.destroyRef.onDestroy(() => {
      if (this.toastTimerId !== null) {
        clearTimeout(this.toastTimerId);
      }
    });
  }

  protected reloadProfile(): void {
    this.currentUserStore.reloadCurrentUser();
    this.profileCardResource.reload();
  }

  protected discardAccountName(): void {
    const activeUser = this.user();
    if (!activeUser || this.accountForm().submitting()) {
      return;
    }
    this.accountForm().reset();
    this.accountFormModel.set({ name: activeUser.name });
  }

  protected async saveAccountName(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.accountForm, async () => {
      const activeUser = this.user();
      if (!activeUser) {
        return;
      }

      const trimmedName = this.accountFormModel().name.trim();
      if (trimmedName.length === 0 || trimmedName === activeUser.name) {
        return;
      }

      this.dismissToast();
      try {
        const updatedUser = await firstValueFrom(
          this.profileApi.updateUserProfile({ newName: trimmedName }),
        );
        this.currentUserStore.setCurrentUser(updatedUser);
        this.profileCardResource.value.update((currentCard) =>
          currentCard ? { ...currentCard, name: updatedUser.name } : currentCard,
        );
        this.accountForm().reset();
        this.accountFormModel.set({ name: updatedUser.name });
        this.showToast('success', 'Perfil atualizado.');
      } catch (error) {
        const apiError = toApiError(error);
        if (
          apiError.status === 400 &&
          (apiError.fieldErrors['newName'] || apiError.fieldErrors['name'])
        ) {
          this.serverNameError.set('Informe seu nome.');
        } else {
          this.showToast('error', apiError.message);
        }
      }
    });
  }

  protected async handleProfilePictureSelected(event: Event): Promise<void> {
    const inputElement = event.target as HTMLInputElement;
    const selectedFile = inputElement.files?.[0];
    inputElement.value = '';
    if (!selectedFile || this.isUpdatingProfilePicture()) {
      return;
    }

    this.profilePictureErrorMessage.set('');
    this.isUpdatingProfilePicture.set(true);
    try {
      const updatedUser = await firstValueFrom(
        this.profileApi.updateUserProfilePicture(selectedFile),
      );
      this.currentUserStore.setCurrentUser(updatedUser);
      this.profileCardResource.reload();
      this.showToast('success', 'Perfil atualizado.');
    } catch (error) {
      const apiError = toApiError(error);
      this.profilePictureErrorMessage.set(
        apiError.status === 400 || apiError.status === 413
          ? this.INVALID_IMAGE_MESSAGE
          : apiError.message,
      );
    } finally {
      this.isUpdatingProfilePicture.set(false);
    }
  }

  protected async handleCardPictureSelected(event: Event): Promise<void> {
    const inputElement = event.target as HTMLInputElement;
    const selectedFile = inputElement.files?.[0];
    inputElement.value = '';
    if (!selectedFile || this.isUploadingCardPicture() || this.isRemovingCardPicture()) {
      return;
    }

    this.cardPictureErrorMessage.set('');
    this.isUploadingCardPicture.set(true);
    try {
      const updatedCard = await firstValueFrom(this.profileApi.updateMyCardPicture(selectedFile));
      this.profileCardResource.value.set(updatedCard);
      this.showToast('success', 'Foto da carta atualizada.');
    } catch (error) {
      const apiError = toApiError(error);
      this.cardPictureErrorMessage.set(
        apiError.status === 400 || apiError.status === 413
          ? this.INVALID_IMAGE_MESSAGE
          : apiError.message,
      );
    } finally {
      this.isUploadingCardPicture.set(false);
    }
  }

  protected async resetCardPictureToProfile(): Promise<void> {
    if (
      !this.hasCustomCardPicture() ||
      this.isUploadingCardPicture() ||
      this.isRemovingCardPicture()
    ) {
      return;
    }

    this.cardPictureErrorMessage.set('');
    this.isRemovingCardPicture.set(true);
    try {
      const updatedCard = await firstValueFrom(this.profileApi.removeMyCardPicture());
      this.profileCardResource.value.set(updatedCard);
      this.showToast('success', 'Foto da carta atualizada.');
    } catch (error) {
      this.cardPictureErrorMessage.set(toApiError(error).message);
    } finally {
      this.isRemovingCardPicture.set(false);
    }
  }

  protected openChangeEmailDialog(): void {
    this.changeEmailDialog()?.openDialog();
  }

  protected openChangePasswordDialog(): void {
    this.changePasswordDialog()?.openDialog();
  }

  protected openDeleteAccountDialog(): void {
    this.deleteAccountDialog()?.openDialog();
  }

  protected handleEmailUpdated(updatedUser: User): void {
    this.currentUserStore.setCurrentUser(updatedUser);
    this.showToast('success', 'E-mail alterado.');
  }

  protected handlePasswordUpdated(): void {
    this.showToast('success', 'Senha alterada.');
  }

  protected handleAccountDeleted(): void {
    this.sessionStore.signOut();
  }

  protected dismissToast(): void {
    if (this.toastTimerId !== null) {
      clearTimeout(this.toastTimerId);
      this.toastTimerId = null;
    }
    this.toast.set(null);
  }

  private showToast(tone: 'success' | 'error', message: string): void {
    if (this.toastTimerId !== null) {
      clearTimeout(this.toastTimerId);
    }
    this.toast.set({ tone, message });
    this.toastTimerId = setTimeout(() => {
      this.toast.set(null);
      this.toastTimerId = null;
    }, this.TOAST_DURATION_MS);
  }
}
