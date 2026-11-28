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
import {
  form,
  FormField,
  maxLength,
  submit,
  validate,
} from '@angular/forms/signals';
import { firstValueFrom } from 'rxjs';

import { toApiError } from 'app/core/http/api-error';
import { Icon } from 'app/shared/icon/icon';
import {
  formatLocalDateIso,
  parseLocalDateTime,
} from 'app/shared/utils/local-date-time';
import { Match } from 'app/features/matches/data-access/match.model';
import { MatchesApi } from 'app/features/matches/data-access/matches.api';

@Component({
  selector: 'app-schedule-match-dialog',
  imports: [FormField, Icon],
  templateUrl: './schedule-match-dialog.html',
})
export class ScheduleMatchDialog {
  protected readonly LOCATION_MAX_LENGTH = 200;
  protected readonly MIN_SLOTS = 2;
  protected readonly MAX_SLOTS = 50;
  private readonly DEFAULT_SLOTS = 10;

  public readonly groupId = input.required<string>();
  public readonly matchScheduled = output<Match>();

  private readonly matchesApi = inject(MatchesApi);
  private readonly dialogElement = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');

  protected readonly scheduleFormModel = signal({
    date: '',
    time: '',
    location: '',
    slots: this.DEFAULT_SLOTS,
  });

  protected readonly scheduleForm = form(this.scheduleFormModel, (path) => {
    validate(path.date, ({ value }) => {
      const dateValue = value();
      if (!dateValue) {
        return { kind: 'dateRequired', message: 'Informe a data da partida.' };
      }
      const todayIso = formatLocalDateIso(new Date());
      if (dateValue < todayIso) {
        return { kind: 'datePast', message: 'Escolha uma data no futuro.' };
      }
      return undefined;
    });

    validate(path.time, ({ value, valueOf }) => {
      const timeValue = value();
      if (!timeValue) {
        return { kind: 'timeRequired', message: 'Informe o horário da partida.' };
      }
      const dateValue = valueOf(path.date);
      const todayIso = formatLocalDateIso(new Date());
      if (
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
      if (
        typeof slotsValue !== 'number' ||
        !Number.isInteger(slotsValue) ||
        slotsValue < this.MIN_SLOTS ||
        slotsValue > this.MAX_SLOTS
      ) {
        return {
          kind: 'slotsRange',
          message: `Informe entre ${this.MIN_SLOTS} e ${this.MAX_SLOTS} vagas.`,
        };
      }
      return undefined;
    });
  });

  protected readonly serverErrorMessage = signal('');

  protected readonly dateErrorMessage = computed(() => {
    const dateField = this.scheduleForm.date();
    return dateField.touched() && dateField.invalid()
      ? (dateField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly timeErrorMessage = computed(() => {
    const timeField = this.scheduleForm.time();
    return timeField.touched() && timeField.invalid()
      ? (timeField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly locationErrorMessage = computed(() => {
    const locationField = this.scheduleForm.location();
    return locationField.touched() && locationField.invalid()
      ? (locationField.errors().at(0)?.message ?? '')
      : '';
  });

  protected readonly slotsErrorMessage = computed(() => {
    const slotsField = this.scheduleForm.slots();
    return slotsField.invalid() ? (slotsField.errors().at(0)?.message ?? '') : '';
  });

  public openDialog(): void {
    this.scheduleForm().reset();
    this.scheduleFormModel.set({
      date: '',
      time: '',
      location: '',
      slots: this.DEFAULT_SLOTS,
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
    this.scheduleFormModel.update((current) => {
      const baseSlots = Number.isFinite(current.slots)
        ? Math.trunc(current.slots)
        : this.DEFAULT_SLOTS;
      return {
        ...current,
        slots: Math.min(this.MAX_SLOTS, Math.max(this.MIN_SLOTS, baseSlots + delta)),
      };
    });
  }

  protected clearServerError(): void {
    if (this.serverErrorMessage()) {
      this.serverErrorMessage.set('');
    }
  }

  protected async submitScheduleMatch(event: Event): Promise<void> {
    event.preventDefault();
    await submit(this.scheduleForm, async () => {
      this.serverErrorMessage.set('');
      try {
        const { date, time, location, slots } = this.scheduleFormModel();
        const createdMatch = await firstValueFrom(
          this.matchesApi.createMatch(this.groupId(), {
            scheduledAt: `${date}T${time}:00`,
            location: location.trim(),
            slots,
          }),
        );
        this.closeDialog();
        this.matchScheduled.emit(createdMatch);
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
}
