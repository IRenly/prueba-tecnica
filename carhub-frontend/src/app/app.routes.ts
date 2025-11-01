import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth';
import { adminGuard } from './core/guards/admin';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./features/dashboard/dashboard').then(m => m.Dashboard)
  },
  {
    path: 'auth',
    children: [
      {
        path: 'login',
        loadComponent: () => import('./features/auth/pages/login/login').then(m => m.Login)
      },
      {
        path: 'register',
        loadComponent: () => import('./features/auth/pages/register/register').then(m => m.Register)
      },
      {
        path: 'profile',
        canActivate: [authGuard],
        loadComponent: () => import('./features/auth/pages/profile/profile').then(m => m.Profile)
      }
    ]
  },
  {
    path: 'cars',
    canActivate: [authGuard],
    children: [
      {
        path: '',
        loadComponent: () => import('./features/cars/pages/cars-list/cars-list').then(m => m.CarsList)
      },
      {
        path: 'new',
        loadComponent: () => import('./features/cars/pages/car-form/car-form').then(m => m.CarForm)
      },
      {
        path: ':id/edit',
        loadComponent: () => import('./features/cars/pages/car-form/car-form').then(m => m.CarForm)
      }
    ]
  },
  {
    path: 'admin',
    canActivate: [authGuard, adminGuard],
    children: [
      {
        path: 'users',
        loadComponent: () => import('./features/admin/pages/users-list/users-list').then(m => m.UsersList)
      }
    ]
  }
];
