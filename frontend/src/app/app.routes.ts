import { Routes } from '@angular/router';

import { authGuard, guestGuard } from 'app/core/auth/auth.guard';
import { groupAdminGuard } from 'app/features/groups/data-access/group-admin.guard';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    title: 'Entrar · BabaLegends',
    loadComponent: () => import('app/features/auth/login/login').then((m) => m.Login),
  },
  {
    path: 'register',
    canActivate: [guestGuard],
    title: 'Criar conta · BabaLegends',
    loadComponent: () => import('app/features/auth/register/register').then((m) => m.Register),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('app/layout/shell/shell').then((m) => m.Shell),
    children: [
      {
        path: '',
        pathMatch: 'full',
        loadComponent: () => import('app/layout/home-redirect').then((m) => m.HomeRedirect),
      },
      {
        path: 'profile',
        title: 'Perfil · BabaLegends',
        data: { title: 'Perfil' },
        loadComponent: () => import('app/features/profile/profile').then((m) => m.Profile),
      },
      {
        path: 'groups/new',
        title: 'Novo grupo · BabaLegends',
        data: { title: 'Novo Grupo' },
        loadComponent: () =>
          import('app/features/groups/create-group/create-group').then((m) => m.CreateGroup),
      },
      {
        path: 'groups/:groupId/settings',
        canActivate: [groupAdminGuard],
        title: 'Configurações · BabaLegends',
        data: { title: 'Configurações' },
        loadComponent: () => 
          import('app/features/groups/group-settings/group-settings').then((m) => m.GroupSettings),
      },
      {
        path: 'groups/:groupId',
        title: 'Painel · BabaLegends',
        data: { title: 'Painel Geral' },
        loadComponent: () =>
          import('app/features/dashboard/dashboard').then((m) => m.Dashboard),
      },
      {
        path: 'groups/:groupId/matches',
        title: 'Partidas · BabaLegends',
        data: { title: 'Partidas' },
        loadComponent: () =>
          import('app/features/matches/matches-list/matches-list').then((m) => m.MatchesList),
      },
      {
        path: 'groups/:groupId/matches/:matchId',
        title: 'Partida · BabaLegends',
        data: { section: 'Partidas', sectionPath: 'matches', title: 'Partida' },
        loadComponent: () =>
          import('app/features/matches/match-detail/match-detail').then((m) => m.MatchDetail),
      },
      {
        path: 'groups/:groupId/members',
        title: 'Membros · BabaLegends',
        data: { title: 'Membros' },
        loadComponent: () =>
          import('app/features/groups/members-list/members-list').then((m) => m.MembersList),
      },
      {
        path: 'groups/:groupId/my-card',
        title: 'Minha carta · BabaLegends',
        data: { title: 'Minha carta' },
        loadComponent: () =>
          import('app/features/groups/my-card/my-card').then((m) => m.MyCard),
      },
    ],
  },
  {
    path: '**',
    title: 'Não encontrado · BabaLegends',
    loadComponent: () => import('app/shared/not-found/not-found').then((m) => m.NotFound),
  },
];
