import { Component, computed, input } from '@angular/core';

/** "7 de 10 vagas confirmadas" with a progress bar. */
@Component({
  selector: 'app-slots-progress',
  template: `
    <div class="flex items-center justify-between">
      <p class="font-display font-semibold tracking-ui">
        {{ confirmedCount() }} de {{ slots() }} vagas confirmadas
      </p>
      <p class="text-xs font-bold tracking-ui text-primary">{{ filledPercentage() }}%</p>
    </div>
    <div
      class="h-2.5 overflow-hidden rounded-full bg-surface-high"
      role="progressbar"
      aria-label="Vagas preenchidas"
      aria-valuemin="0"
      aria-valuemax="100"
      [attr.aria-valuenow]="filledPercentage()"
    >
      <div class="h-full rounded-full bg-success" [style.width.%]="filledPercentage()"></div>
    </div>
  `,
  host: {
    class: 'flex flex-col gap-2 rounded-xl border border-border bg-surface-raised/50 p-[17px]',
  },
})
export class SlotsProgress {
  public readonly confirmedCount = input.required<number>();
  public readonly slots = input.required<number>();

  protected readonly filledPercentage = computed(() =>
    this.slots() > 0
      ? Math.min(100, Math.round((this.confirmedCount() * 100) / this.slots()))
      : 0,
  );
}
