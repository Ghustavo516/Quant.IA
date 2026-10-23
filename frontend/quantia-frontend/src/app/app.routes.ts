import { Routes } from '@angular/router';
import { AuthComponent } from './features/auth/auth.component';
import { HomeComponent } from './features/home/home.component';
import {RegistrationComponent} from './features/registration/registration.component';
import {CarteiraComponent} from './features/carteira/carteira.component';

export const routes: Routes = [
  { path: 'login', component: AuthComponent, title: 'Entrar | Quant.IA' },
  { path: 'register', component: RegistrationComponent, title: 'Registre-se | Quant.IA' },
  { path: 'dashboard', component: HomeComponent, title: 'Dashboard | Quant.IA' },
  { path: 'carteiras', component: CarteiraComponent, title: 'Carteiras | Quant.IA' },
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: '**', redirectTo: 'login' },
];
