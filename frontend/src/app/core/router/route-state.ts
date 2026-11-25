import { inject, Signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRouteSnapshot, NavigationEnd, Router } from '@angular/router';
import { filter, map } from 'rxjs';

/** Returns the value of a route param, looking from the root down to the deepest active child. */
export function findRouteParam(root: ActivatedRouteSnapshot, paramName: string): string | undefined {
  let paramValue: string | undefined;
  for (let route: ActivatedRouteSnapshot | null = root; route; route = route.firstChild) {
    paramValue = route.params[paramName] ?? paramValue;
  }
  return paramValue;
}

/** Returns a `data` entry of the active route tree. The deepest route that defines it wins. */
export function findRouteData<T>(root: ActivatedRouteSnapshot, dataKey: string): T | undefined {
  let dataValue: T | undefined;
  for (let route: ActivatedRouteSnapshot | null = root; route; route = route.firstChild) {
    dataValue = (route.data[dataKey] as T | undefined) ?? dataValue;
  }
  return dataValue;
}

/**
 * Exposes a value derived from the active route as a signal. The URL stays the single source of
 * truth: the value is read again after every navigation and can never be set by hand.
 * Must be called in an injection context.
 */
export function routeSignal<T>(select: (root: ActivatedRouteSnapshot) => T): Signal<T> {
  const router = inject(Router);
  const readRouteValue = () => select(router.routerState.snapshot.root);
  return toSignal(
    router.events.pipe(
      filter((event) => event instanceof NavigationEnd),
      map(readRouteValue),
    ),
    { initialValue: readRouteValue() },
  );
}
