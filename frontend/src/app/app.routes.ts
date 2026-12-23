import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { Projects } from './pages/projects/projects';
import { Board } from './pages/board/board';
import { Account } from './pages/account/account';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'projects', component: Projects, canActivate: [authGuard] },
  { path: 'projects/:id', component: Board, canActivate: [authGuard] },
  { path: 'account', component: Account, canActivate: [authGuard] },
  { path: '', redirectTo: 'projects', pathMatch: 'full' },
  { path: '**', redirectTo: 'projects' }
];