import { Routes } from '@angular/router';

import { authGuard, guestGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    title: 'Entrar · BabaLegends',
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell/shell').then((m) => m.Shell),
    children: [
      {
        path: '',
        pathMatch: 'full',
        loadComponent: () => import('./layout/home-redirect').then((m) => m.HomeRedirect),
      },
      {
        path: 'groups/new',
        title: 'Novo grupo · BabaLegends',
        data: { title: 'Novo Grupo' },
        loadComponent: () =>
          import('./features/groups/create-group/create-group').then((m) => m.CreateGroup),
      },
      {
        path: 'groups/:groupId',
        title: 'Painel · BabaLegends',
        data: { title: 'Painel Geral' },
        loadComponent: () =>
          import('./features/dashboard/dashboard').then((m) => m.Dashboard),
      },
    ],
  },
  {
    path: '**',
    title: 'Não encontrado · BabaLegends',
    loadComponent: () => import('./layout/not-found/not-found').then((m) => m.NotFound),
  },
];
