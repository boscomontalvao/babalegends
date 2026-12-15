import { Component, computed, DestroyRef, inject, input, output, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom, Subscription } from 'rxjs';

import { ApiError, toApiError } from 'app/core/http/api-error';
import {
  CardAttributeKey,
  Member,
  UpdateGroupCardRequest,
} from 'app/features/groups/data-access/group.model';
import { GroupsApi } from 'app/features/groups/data-access/groups.api';
import {
  buildCardAttributeRows,
  CardAttributeRow,
} from 'app/features/groups/my-card/my-card-view';
import { Icon } from 'app/shared/icon/icon';
import { CardTier, PlayerCard as PlayerCardData } from 'app/shared/player-card/card.model';
import { resolveCardTier } from 'app/shared/player-card/card-tier';
import { PlayerCard } from 'app/shared/player-card/player-card';

type DrawerMode = 'view' | 'edit';
type CardEditTab = 'attributes' | 'overall';
type SaveErrorKind = 'pending_votes' | 'scheduled_teams' | 'generic';

interface AttributeFieldDefinition {
  key: CardAttributeKey;
  cardField: 'pace' | 'shooting' | 'passing' | 'dribbling' | 'defending' | 'physicality';
  label: string;
  shortLabel: string;
}

interface AttributeInputRow {
  key: CardAttributeKey;
  label: string;
  shortLabel: string;
  originalValue: number;
  rawValue: string;
  parsedValue: number | null;
  isValid: boolean;
  isChanged: boolean;
  inputId: string;
}

@Component({
  selector: 'app-member-card-drawer',
  imports: [Icon, PlayerCard, RouterLink],
  templateUrl: './member-card-drawer.html',
  styleUrl: './member-card-drawer.css',
  host: {
    '(document:keydown.escape)': 'handleEscapeKey()',
  },
})
export class MemberCardDrawer {
  private readonly MIN_CARD_SCORE = 0;
  private readonly MAX_CARD_SCORE = 99;
  private readonly SCORE_PATTERN = /^\d{1,2}$/;

  private readonly ATTRIBUTE_FIELDS: readonly AttributeFieldDefinition[] = [
    { key: 'PACE', cardField: 'pace', label: 'Ritmo', shortLabel: 'RIT' },
    { key: 'SHOOTING', cardField: 'shooting', label: 'Chute', shortLabel: 'CHU' },
    { key: 'PASSING', cardField: 'passing', label: 'Passe', shortLabel: 'PAS' },
    { key: 'DRIBBLING', cardField: 'dribbling', label: 'Drible', shortLabel: 'DRI' },
    { key: 'DEFENDING', cardField: 'defending', label: 'Defesa', shortLabel: 'DEF' },
    { key: 'PHYSICALITY', cardField: 'physicality', label: 'Físico', shortLabel: 'FIS' },
  ];

  private readonly OVERALL_BADGE_CLASSES: Record<Exclude<CardTier, 'LEGENDARY'>, string> = {
    BRONZE:
      'inline-flex items-center justify-center rounded-lg border border-bronze/30 bg-surface px-3.25 py-1.5 font-display text-xl leading-5 font-bold text-bronze tabular-nums',
    SILVER:
      'inline-flex items-center justify-center rounded-lg border border-silver bg-surface px-3.25 py-1.5 font-display text-xl leading-5 font-bold text-silver tabular-nums',
    GOLD: 'inline-flex items-center justify-center rounded-lg border border-gold-card-light/40 bg-surface px-3.25 py-1.5 font-display text-xl leading-5 font-bold text-gold-card-light tabular-nums',
  };

  public readonly groupId = input.required<string>();
  public readonly isAdmin = input.required<boolean>();
  public readonly cardSaved = output<PlayerCardData>();
  public readonly actionFailed = output<ApiError>();

  private readonly groupsApi = inject(GroupsApi);
  private readonly destroyRef = inject(DestroyRef);

  private activeLoadSubscription: Subscription | null = null;

  protected readonly isOpen = signal(false);
  protected readonly mode = signal<DrawerMode>('view');
  protected readonly openedInMode = signal<DrawerMode>('view');
  protected readonly editTab = signal<CardEditTab>('attributes');
  protected readonly targetMember = signal<Member | null>(null);

  protected readonly loadedCard = signal<PlayerCardData | null>(null);
  protected readonly isLoadingCard = signal(false);
  protected readonly loadErrorMessage = signal<string | null>(null);

  protected readonly isSaving = signal(false);
  protected readonly saveErrorKind = signal<SaveErrorKind | null>(null);
  protected readonly saveErrorMessage = signal('');

  protected readonly attributeInputs = signal<Record<CardAttributeKey, string>>({
    PACE: '',
    SHOOTING: '',
    PASSING: '',
    DRIBBLING: '',
    DEFENDING: '',
    PHYSICALITY: '',
  });
  protected readonly overallInput = signal('');

  protected readonly displayMemberName = computed(
    () => this.loadedCard()?.name ?? this.targetMember()?.name ?? '',
  );

  protected readonly drawerTitle = computed(() =>
    this.mode() === 'edit'
      ? `Editar carta de ${this.displayMemberName()}`
      : `Carta de ${this.displayMemberName()}`,
  );

  protected readonly viewAttributeRows = computed<CardAttributeRow[]>(() => {
    const activeCard = this.loadedCard();
    return activeCard ? buildCardAttributeRows(activeCard) : [];
  });

  protected readonly viewCardTier = computed<CardTier>(() =>
    resolveCardTier(this.loadedCard()?.overall ?? 0),
  );

  protected readonly viewOverallBadgeClasses = computed(() => {
    const tier = this.viewCardTier();
    return tier === 'LEGENDARY' ? '' : this.OVERALL_BADGE_CLASSES[tier];
  });

  protected readonly attributeInputRows = computed<AttributeInputRow[]>(() => {
    const activeCard = this.loadedCard();
    if (!activeCard) {
      return [];
    }

    const rawValues = this.attributeInputs();
    return this.ATTRIBUTE_FIELDS.map((field) => {
      const originalValue = activeCard[field.cardField];
      const rawValue = rawValues[field.key];
      const parsedValue = this.parseCardScore(rawValue);
      return {
        key: field.key,
        label: field.label,
        shortLabel: field.shortLabel,
        originalValue,
        rawValue,
        parsedValue,
        isValid: parsedValue !== null,
        isChanged: parsedValue !== null && parsedValue !== originalValue,
        inputId: `card-attribute-${field.key.toLowerCase()}`,
      };
    });
  });

  protected readonly hasInvalidAttributeInput = computed(() =>
    this.attributeInputRows().some((row) => !row.isValid),
  );

  protected readonly parsedOverallInput = computed(() => this.parseCardScore(this.overallInput()));

  protected readonly isOverallInputValid = computed(() => this.parsedOverallInput() !== null);

  protected readonly isOverallInputChanged = computed(() => {
    const activeCard = this.loadedCard();
    const parsedOverall = this.parsedOverallInput();
    return activeCard !== null && parsedOverall !== null && parsedOverall !== activeCard.overall;
  });

  protected readonly previewCard = computed<PlayerCardData | null>(() => {
    const activeCard = this.loadedCard();
    if (!activeCard) {
      return null;
    }

    if (this.mode() === 'view') {
      return activeCard;
    }

    if (this.editTab() === 'overall') {
      return {
        ...activeCard,
        overall: this.parsedOverallInput() ?? activeCard.overall,
      };
    }

    const rows = this.attributeInputRows();
    const valuesByField: Record<AttributeFieldDefinition['cardField'], number> = {
      pace: activeCard.pace,
      shooting: activeCard.shooting,
      passing: activeCard.passing,
      dribbling: activeCard.dribbling,
      defending: activeCard.defending,
      physicality: activeCard.physicality,
    };

    for (const [index, field] of this.ATTRIBUTE_FIELDS.entries()) {
      valuesByField[field.cardField] = rows[index]?.parsedValue ?? activeCard[field.cardField];
    }

    const average = Math.round(
      (valuesByField.pace +
        valuesByField.shooting +
        valuesByField.passing +
        valuesByField.dribbling +
        valuesByField.defending +
        valuesByField.physicality) /
        6,
    );

    return {
      ...activeCard,
      ...valuesByField,
      overall: Math.min(this.MAX_CARD_SCORE, Math.max(this.MIN_CARD_SCORE, average)),
    };
  });

  protected readonly previewOverallTier = computed<CardTier>(() =>
    resolveCardTier(this.previewCard()?.overall ?? 0),
  );

  protected readonly previewOverallBadgeClasses = computed(() => {
    const tier = this.previewOverallTier();
    return tier === 'LEGENDARY' ? '' : this.OVERALL_BADGE_CLASSES[tier];
  });

  protected readonly hasPreviewOverallChanged = computed(() => {
    const activeCard = this.loadedCard();
    const preview = this.previewCard();
    return activeCard !== null && preview !== null && preview.overall !== activeCard.overall;
  });

  protected readonly canSaveCard = computed(() => {
    const activeCard = this.loadedCard();
    if (!activeCard || this.isSaving() || this.isLoadingCard()) {
      return false;
    }

    if (this.editTab() === 'overall') {
      const parsedOverall = this.parsedOverallInput();
      if (parsedOverall === null) {
        return false;
      }
      return parsedOverall !== activeCard.overall || activeCard.calibrated === false;
    }

    const rows = this.attributeInputRows();
    if (rows.some((row) => !row.isValid)) {
      return false;
    }
    return rows.some((row) => row.isChanged);
  });

  public constructor() {
    this.destroyRef.onDestroy(() => {
      this.cancelActiveLoad();
    });
  }

  public openViewDrawer(member: Member): void {
    this.openDrawer(member, 'view');
  }

  public openEditDrawer(member: Member): void {
    this.openDrawer(member, 'edit');
  }

  public closeDrawer(): void {
    if (this.isSaving()) {
      return;
    }
    this.cancelActiveLoad();
    this.isOpen.set(false);
    this.saveErrorKind.set(null);
    this.saveErrorMessage.set('');
  }

  protected handleEscapeKey(): void {
    if (this.isOpen()) {
      this.closeDrawer();
    }
  }

  protected reloadMemberCard(): void {
    const member = this.targetMember();
    if (member) {
      this.fetchMemberCard(member.userId);
    }
  }

  protected enterEditMode(): void {
    const activeCard = this.loadedCard();
    if (!activeCard || !this.isAdmin()) {
      return;
    }

    this.initializeEditDraft(activeCard);
    this.editTab.set('attributes');
    this.saveErrorKind.set(null);
    this.saveErrorMessage.set('');
    this.mode.set('edit');
  }

  protected cancelEditMode(): void {
    if (this.isSaving()) {
      return;
    }

    this.saveErrorKind.set(null);
    this.saveErrorMessage.set('');
    if (this.openedInMode() === 'view') {
      const activeCard = this.loadedCard();
      if (activeCard) {
        this.initializeEditDraft(activeCard);
      }
      this.mode.set('view');
      return;
    }

    this.closeDrawer();
  }

  protected selectEditTab(tab: CardEditTab): void {
    if (this.isSaving() || this.editTab() === tab) {
      return;
    }
    this.editTab.set(tab);
  }

  protected updateAttributeInput(key: CardAttributeKey, value: string): void {
    this.attributeInputs.update((currentValues) => ({
      ...currentValues,
      [key]: value,
    }));
  }

  protected updateOverallInput(value: string): void {
    this.overallInput.set(value);
  }

  protected dismissSaveError(): void {
    this.saveErrorKind.set(null);
    this.saveErrorMessage.set('');
  }

  protected async saveCardChanges(): Promise<void> {
    const activeCard = this.loadedCard();
    const request = this.buildUpdateCardRequest();
    if (!activeCard || !request || this.isSaving()) {
      return;
    }

    this.isSaving.set(true);
    this.saveErrorKind.set(null);
    this.saveErrorMessage.set('');

    try {
      const updatedCard = await firstValueFrom(
        this.groupsApi.updateMemberGroupCard(this.groupId(), activeCard.userId, request),
      );
      this.loadedCard.set(updatedCard);
      this.initializeEditDraft(updatedCard);
      this.cardSaved.emit(updatedCard);
      this.openedInMode.set('view');
      this.mode.set('view');
    } catch (error) {
      this.handleSaveError(toApiError(error));
    } finally {
      this.isSaving.set(false);
    }
  }

  private openDrawer(member: Member, initialMode: DrawerMode): void {
    this.targetMember.set(member);
    this.openedInMode.set(initialMode);
    this.mode.set(initialMode);
    this.editTab.set('attributes');
    this.loadedCard.set(null);
    this.loadErrorMessage.set(null);
    this.saveErrorKind.set(null);
    this.saveErrorMessage.set('');
    this.isOpen.set(true);
    this.fetchMemberCard(member.userId);
  }

  private fetchMemberCard(userId: string): void {
    this.cancelActiveLoad();
    this.isLoadingCard.set(true);
    this.loadErrorMessage.set(null);

    this.activeLoadSubscription = this.groupsApi
      .getMemberGroupCard(this.groupId(), userId)
      .subscribe({
        next: (card) => {
          this.loadedCard.set(card);
          this.initializeEditDraft(card);
          this.isLoadingCard.set(false);
          this.activeLoadSubscription = null;
        },
        error: (error: unknown) => {
          this.isLoadingCard.set(false);
          this.activeLoadSubscription = null;
          const apiError = toApiError(error);
          if (apiError.status === 404) {
            this.isOpen.set(false);
            this.actionFailed.emit(apiError);
            return;
          }
          this.loadErrorMessage.set(apiError.message);
        },
      });
  }

  private cancelActiveLoad(): void {
    this.activeLoadSubscription?.unsubscribe();
    this.activeLoadSubscription = null;
  }

  private initializeEditDraft(card: PlayerCardData): void {
    this.attributeInputs.set({
      PACE: String(card.pace),
      SHOOTING: String(card.shooting),
      PASSING: String(card.passing),
      DRIBBLING: String(card.dribbling),
      DEFENDING: String(card.defending),
      PHYSICALITY: String(card.physicality),
    });
    this.overallInput.set(String(card.overall));
  }

  private parseCardScore(rawValue: string): number | null {
    const trimmedValue = rawValue.trim();
    if (!this.SCORE_PATTERN.test(trimmedValue)) {
      return null;
    }

    const parsedNumber = Number.parseInt(trimmedValue, 10);
    if (parsedNumber < this.MIN_CARD_SCORE || parsedNumber > this.MAX_CARD_SCORE) {
      return null;
    }
    return parsedNumber;
  }

  private buildUpdateCardRequest(): UpdateGroupCardRequest | null {
    const activeCard = this.loadedCard();
    if (!activeCard) {
      return null;
    }

    if (this.editTab() === 'overall') {
      const parsedOverall = this.parsedOverallInput();
      if (
        parsedOverall === null ||
        (parsedOverall === activeCard.overall && activeCard.calibrated !== false)
      ) {
        return null;
      }
      return { overall: parsedOverall };
    }

    const changedAttributes: Partial<Record<CardAttributeKey, number>> = {};
    let hasChanges = false;

    for (const row of this.attributeInputRows()) {
      if (row.parsedValue === null) {
        return null;
      }
      if (row.isChanged) {
        changedAttributes[row.key] = row.parsedValue;
        hasChanges = true;
      }
    }

    return hasChanges ? { attributes: changedAttributes } : null;
  }

  private handleSaveError(apiError: ApiError): void {
    if (apiError.status === 403 || apiError.status === 404) {
      this.isOpen.set(false);
      this.actionFailed.emit(apiError);
      return;
    }

    if (apiError.status === 409) {
      const normalizedDetail = apiError.message.toLowerCase();
      if (normalizedDetail.includes('pending match votes')) {
        this.saveErrorKind.set('pending_votes');
        this.saveErrorMessage.set(
          'Este jogador participou de uma partida cuja votação ainda não foi aplicada. Tente de novo depois do fechamento da votação.',
        );
        return;
      }

      if (normalizedDetail.includes('scheduled match')) {
        this.saveErrorKind.set('scheduled_teams');
        this.saveErrorMessage.set(
          'Este jogador está nos times de uma partida agendada. Apague os times dessa partida para editar a carta.',
        );
        return;
      }
    }

    this.saveErrorKind.set('generic');
    this.saveErrorMessage.set(apiError.message);
  }
}
