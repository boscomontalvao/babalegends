import { Service, signal } from '@angular/core';

/**
 * Holds a dynamic leaf label for the topbar breadcrumb when a screen's title comes from loaded
 * resource data (for example, `Quinta, 26 Nov` on a match detail route). Screens set it while
 * mounted and clear it on destroy.
 */
@Service()
export class BreadcrumbLabelStore {
  private readonly customLeafLabel = signal<string | undefined>(undefined);

  public readonly leafLabel = this.customLeafLabel.asReadonly();

  public setLeafLabel(label: string | undefined): void {
    this.customLeafLabel.set(label);
  }

  public clearLeafLabel(): void {
    this.customLeafLabel.set(undefined);
  }
}
