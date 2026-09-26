import { Routes } from '@angular/router';
import { AuthComponent } from './features/auth/auth.component';
import { HomeComponent } from './features/home/home.component';

export const routes: Routes = [
  { path: 'login', component: AuthComponent, title: 'Entrar | Quant.IA' },
  { path: 'dashboard', component: HomeComponent, title: 'Dashboard | Quant.IA' },
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: '**', redirectTo: 'login' },
];
