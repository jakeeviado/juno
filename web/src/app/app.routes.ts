import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { MainLayout } from './layouts/main-layout/main-layout';
import { Home } from './pages/home/home';

export const routes: Routes = [
  {
    path: '',
    component: Login
  },
  {
      path: 'main',
      component: MainLayout,
      children: [
        {
          path: '',
          redirectTo: 'home',
          pathMatch: 'full'
        },
        {
          path: 'home',
          component: Home
        },
      ]
    },
  {
    path: '**',
    redirectTo: ''
  }
];
