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
      {
        path: 'groups/:groupId/matches',
        title: 'Partidas · BabaLegends',
        data: { title: 'Partidas' },
        loadComponent: () =>
          import('./features/matches/matches-list/matches-list').then((m) => m.MatchesList),
      },
      {
        path: 'groups/:groupId/matches/:matchId',
        title: 'Partida · BabaLegends',
        data: { section: 'Partidas', sectionPath: 'matches', title: 'Partida' },
        loadComponent: () =>
          import('./features/matches/match-detail/match-detail').then((m) => m.MatchDetail),
      },
    ],
  },
  {
    path: '**',
    title: 'Não encontrado · BabaLegends',
    loadComponent: () => import('./shared/not-found/not-found').then((m) => m.NotFound),
  },
];
