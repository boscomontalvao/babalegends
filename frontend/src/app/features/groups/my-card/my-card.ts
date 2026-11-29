import { Component, computed, inject } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';

import { toApiError } from 'app/core/http/api-error';
import { PlayerCard } from 'app/features/groups/components/player-card';
import { CardTier } from 'app/features/groups/data-access/card.model';
import { CurrentGroup } from 'app/features/groups/data-access/current-group';
import { GroupsApi } from 'app/features/groups/data-access/groups.api';
import {
  buildCardAttributeRows,
  CardAttributeRow,
  OVERALL_BADGE_CLASSES,
  OVERALL_VALUE_CLASSES,
} from 'app/features/groups/my-card/my-card-view';
import { resolveCardTier } from 'app/features/groups/utils/card-tier';
import { Icon } from 'app/shared/icon/icon';
import { NotFound } from 'app/shared/not-found/not-found';

@Component({
  selector: 'app-my-card',
  imports: [Icon, NotFound, PlayerCard],
  templateUrl: './my-card.html',
  styleUrl: './my-card.css',
})
export class MyCard {
  private readonly currentGroup = inject(CurrentGroup);
  private readonly groupsApi = inject(GroupsApi);

  protected readonly group = this.currentGroup.group;

  private readonly myCardResource = rxResource({
    params: () => this.group()?.id,
    stream: ({ params }) => this.groupsApi.getMyGroupCard(params),
  });

  protected readonly card = computed(() =>
    this.myCardResource.hasValue() ? this.myCardResource.value() : undefined,
  );

  protected readonly isLoading = computed(
    () => !this.myCardResource.hasValue() && this.myCardResource.isLoading(),
  );

  private readonly loadError = computed(() => {
    const error = this.myCardResource.error();
    return error ? toApiError(error) : undefined;
  });

  protected readonly isNotFoundError = computed(() => this.loadError()?.status === 404);

  protected readonly loadErrorMessage = computed(() => {
    const apiError = this.loadError();
    if (!apiError || apiError.status === 404) {
      return undefined;
    }
    return 'Não foi possível carregar sua carta neste grupo.';
  });

  protected readonly cardTier = computed<CardTier>(() => {
    const activeCard = this.card();
    return activeCard ? resolveCardTier(activeCard.overall) : 'BRONZE';
  });

  protected readonly attributeRows = computed<CardAttributeRow[]>(() => {
    const activeCard = this.card();
    return activeCard ? buildCardAttributeRows(activeCard) : [];
  });

  protected readonly overallBadgeClasses = computed(() => {
    const tier = this.cardTier();
    return tier === 'LEGENDARY' ? '' : OVERALL_BADGE_CLASSES[tier];
  });

  protected readonly overallValueClasses = computed(() => {
    const tier = this.cardTier();
    return tier === 'LEGENDARY' ? '' : OVERALL_VALUE_CLASSES[tier];
  });

  protected reloadMyCard(): void {
    this.myCardResource.reload();
  }

  protected preventPlaceholderNavigation(event: Event): void {
    event.preventDefault();
  }
}
