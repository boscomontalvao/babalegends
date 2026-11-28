import {
  Component,
  computed,
  ElementRef,
  inject,
  input,
  output,
  signal,
  viewChild,
} from '@angular/core';
import { form, FormField, maxLength, submit, validate } from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';

import { toApiError } from 'app/core/http/api-error';
import { Icon } from 'app/shared/icon/icon';
import {
  extractDateAndTimeInputs,
  formatLocalDateIso,
  parseLocalDateTime,
} from 'app/shared/utils/local-date-time';
import { Match, UpdateMatchRequest } from 'app/features/matches/data-access/match.model';
import { MatchesApi } from 'app/features/matches/data-access/matches.api';

@Component({
  selector: 'app-edit-match-dialog',
  imports: [FormField, Icon],
  templateUrl: './edit-match-dialog.html',
})
export class EditMatchDialog {
  protected readonly LOCATION_MAX_LENGTH = 200;
  protected readonly MIN_SLOTS = 2;
  protected readonly MAX_SLOTS = 50;

  public readonly match = input<Match>();
  public readonly matchUpdated = output<Match>();

  private readonly matchesApi = inject(MatchesApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');
  private readonly targetMatchOverride = signal<Match | null>(null);
  private readonly resolvedMatch = computed(() => this.targetMatchOverride() ?? this.match());

  protected readonly confirmedCount = computed(() => this.resolvedMatch()?.confirmedCount ?? 0);
  protected readonly minimumAllowedSlots = computed(() =>
    Math.max(this.MIN_SLOTS, this.confirmedCount()),
  );

  protected readonly editFormModel = signal({
    date: '',
    time: '',
    location: '',
    slots: 10,
  });

  protected readonly editForm = form(this.editFormModel, (path) => {
    validate(path.date, ({ value, valueOf }) => {
      const dateValue = value();
      if (!dateValue) {
        return { kind: 'dateRequired', message: 'Informe a data da partida.' };
      }
      const currentMatch = this.resolvedMatch();
      if (!currentMatch) {
        return undefined;
      }
      const initialDateTime = extractDateAndTimeInputs(currentMatch.scheduledAt);
      const timeValue = valueOf(path.time);
      const scheduleChanged =
        dateValue !== initialDateTime.date || timeValue !== initialDateTime.time;
      if (scheduleChanged && dateValue < formatLocalDateIso(new Date())) {
        return { kind: 'datePast', message: 'Escolha uma data no futuro.' };
      }
      return undefined;
    });

    validate(path.time, ({ value, valueOf }) => {
      const timeValue = value();
      if (!timeValue) {
        return { kind: 'timeRequired', message: 'Informe o horário da partida.' };
      }
      const currentMatch = this.resolvedMatch();
      if (!currentMatch) {
        return undefined;
      }
      const dateValue = valueOf(path.date);
      const initialDateTime = extractDateAndTimeInputs(currentMatch.scheduledAt);
      const scheduleChanged =
        dateValue !== initialDateTime.date || timeValue !== initialDateTime.time;
      const todayIso = formatLocalDateIso(new Date());
      if (
        scheduleChanged &&
        dateValue === todayIso &&
        parseLocalDateTime(`${dateValue}T${timeValue}:00`).getTime() <= Date.now()
      ) {
        return { kind: 'timePast', message: 'Escolha um horário no futuro.' };
      }
      return undefined;
    });

    validate(path.location, ({ value }) =>
      value().trim().length === 0
        ? { kind: 'required', message: 'Informe o local.' }
        : undefined,
    );
    maxLength(path.location, this.LOCATION_MAX_LENGTH, {
      message: `O local pode ter no máximo ${this.LOCATION_MAX_LENGTH} caracteres.`,
    });

    validate(path.slots, ({ value }) => {
      const slotsValue = value();
      const confirmedCount = this.confirmedCount();
      const minimumSlots = Math.max(this.MIN_SLOTS, confirmedCount);

      if (typeof slotsValue !== 'number' || !Number.isInteger(slotsValue)) {
        return {
          kind: 'slotsInvalid',
          message: `Informe entre ${minimumSlots} e ${this.MAX_SLOTS} vagas.`,
        };
      }
      if (slotsValue < confirmedCount) {
        return {
          kind: 'slotsBelowConfirmed',
          message: `Vagas não pode ser menor que o número de confirmados (${confirmedCount}).`,
        };
      }
      if (slotsValue < this.MIN_SLOTS || slotsValue > this.MAX_SLOTS) {
        return {
          kind: 'slotsRange',
          message: `Informe entre ${minimumSlots} e ${this.MAX_SLOTS} vagas.`,
        };
      }
      return undefined;
    });
  });

  protected readonly serverErrorMessage = signal('');

  protected readonly dateErrorMessage = computed(() => {
    const dateField = this.editForm.date();
    const timeField = this.editForm.time();
    const interacted =
      dateField.touched() || dateField.dirty() || timeField.touched() || timeField.dirty();
    return interacted && dateField.invalid() ? (dateField.errors().at(0)?.message ?? '') : '';
  });

  protected readonly timeErrorMessage = computed(() => {
    const timeField = this.editForm.time();
    const dateField = this.editForm.date();
    const interacted =
      timeField.touched() || timeField.dirty() || dateField.touched() || dateField.dirty();
    return interacted && timeField.invalid() ? (timeField.errors().at(0)?.message ?? '') : '';
  });

  protected readonly locationErrorMessage = computed(() => {
    const locationField = this.editForm.location();
    return locationField.touched() && locationField.invalid()
      ? (locationField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly slotsErrorMessage = computed(() => {
    const slotsField = this.editForm.slots();
    return slotsField.invalid() ? (slotsField.errors().at(0)?.message ?? '') : '';
  });

  protected readonly hasChanges = computed(() => {
    const payload = this.buildUpdatePayload();
    return (
      payload.scheduledAt !== undefined ||
      payload.location !== undefined ||
      payload.slots !== undefined
    );
  });

  public openDialog(targetMatch?: Match): void {
    if (targetMatch !== undefined) {
      this.targetMatchOverride.set(targetMatch);
    }
    const currentMatch = this.resolvedMatch();
    if (!currentMatch) {
      return;
    }
    const { date, time } = extractDateAndTimeInputs(currentMatch.scheduledAt);
    this.editForm().reset();
    this.editFormModel.set({
      date,
      time,
      location: currentMatch.location,
      slots: currentMatch.slots,
    });
    this.serverErrorMessage.set('');

    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.showModal === 'function') {
      dialog.showModal();
    } else {
      dialog.setAttribute('open', '');
    }
  }

  protected closeDialog(): void {
    const dialog = this.dialogElement().nativeElement;
    if (typeof dialog.close === 'function') {
      dialog.close();
    } else {
      dialog.removeAttribute('open');
    }
  }

  protected adjustSlots(delta: number): void {
    const currentMatch = this.resolvedMatch();
    if (!currentMatch) {
      return;
    }
    this.editFormModel.update((current) => {
      const minimumSlots = this.minimumAllowedSlots();
      const baseSlots = Number.isFinite(current.slots)
        ? Math.trunc(current.slots)
        : currentMatch.slots;
      return {
        ...current,
        slots: Math.min(this.MAX_SLOTS, Math.max(minimumSlots, baseSlots + delta)),
      };
    });
    this.clearServerError();
  }

  protected clearServerError(): void {
    if (this.serverErrorMessage()) {
      this.serverErrorMessage.set('');
    }
  }

  protected async submitEditMatch(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.editForm, async () => {
      const currentMatch = this.resolvedMatch();
      if (!currentMatch) {
        return;
      }
      const payload = this.buildUpdatePayload();
      if (
        payload.scheduledAt === undefined &&
        payload.location === undefined &&
        payload.slots === undefined
      ) {
        return;
      }

      this.serverErrorMessage.set('');
      try {
        const updatedMatch = await firstValueFrom(
          this.matchesApi.updateMatch(currentMatch.id, payload),
        );
        this.closeDialog();
        this.matchUpdated.emit(updatedMatch);
      } catch (error) {
        const apiError = toApiError(error);
        if (apiError.status === 400 && apiError.fieldErrors['scheduledAt']) {
          this.serverErrorMessage.set('Escolha uma data e horário no futuro.');
        } else {
          this.serverErrorMessage.set(apiError.message);
        }
      }
    });
  }

  private buildUpdatePayload(): UpdateMatchRequest {
    const initialMatch = this.resolvedMatch();
    if (!initialMatch) {
      return {};
    }
    const initialDateTime = extractDateAndTimeInputs(initialMatch.scheduledAt);
    const { date, time, location, slots } = this.editFormModel();
    const trimmedLocation = location.trim();

    const payload: UpdateMatchRequest = {};
    if (date !== initialDateTime.date || time !== initialDateTime.time) {
      payload.scheduledAt = `${date}T${time}:00`;
    }
    if (trimmedLocation !== initialMatch.location) {
      payload.location = trimmedLocation;
    }
    if (slots !== initialMatch.slots) {
      payload.slots = slots;
    }
    return payload;
  }
}
