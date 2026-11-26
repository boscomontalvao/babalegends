import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

/**
 * Shown both for unknown URLs (`**`), unknown `:groupId`s, and resources that return 404.
 * Never hints whether a resource exists (see AGENTS.md, HTTP 404).
 */
@Component({
  selector: 'app-not-found',
  imports: [RouterLink],
  template: `
    <div
      [class]="
        embedded()
          ? 'mx-auto flex max-w-md flex-col items-center py-16 text-center'
          : 'flex min-h-dvh flex-col items-center justify-center bg-bg px-4 py-16 text-center'
      "
    >
      <p class="font-display text-stat font-bold leading-[56px] tracking-stat text-text-subtle">
        404
      </p>
      <h1 class="mt-2 font-display text-title font-bold leading-8 tracking-tight text-text">
        Página não encontrada
      </h1>
      <p class="mt-2 text-sm tracking-body text-text-muted">
        O endereço acessado não está disponível.
      </p>
      <a
        routerLink="/"
        class="mt-6 inline-flex h-12 items-center rounded-xl bg-success px-5 font-display text-xl font-bold tracking-ui text-on-primary shadow-md hover:brightness-110"
      >
        Voltar ao início
      </a>
    </div>
  `,
})
export class NotFound {
  /** `true` when rendered inside the authenticated shell instead of taking the whole viewport. */
  public readonly embedded = input(false);
}
