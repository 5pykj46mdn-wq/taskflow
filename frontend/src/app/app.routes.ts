import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

// loadComponent : chaque page est téléchargée seulement quand on l'ouvre
export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./pages/login/login').then(m => m.Login) },
  {
    path: 'projects', canActivate: [authGuard],
    loadComponent: () => import('./pages/projects/projects').then(m => m.Projects)
  },
  {
    path: 'projects/:id', canActivate: [authGuard],
    loadComponent: () => import('./pages/board/board').then(m => m.Board)
  },
  {
    path: 'account', canActivate: [authGuard],
    loadComponent: () => import('./pages/account/account').then(m => m.Account)
  },
  { path: '', redirectTo: 'projects', pathMatch: 'full' },
  { path: '**', redirectTo: 'projects' }
];
