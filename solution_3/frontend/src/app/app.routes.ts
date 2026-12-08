import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/guards/auth.guard';
import { Login } from './features/auth/login/login';
import { PatientForm } from './features/patients/patient-form/patient-form';
import { PatientGrid } from './features/patients/patient-grid/patient-grid';

export const routes: Routes = [
  { path: 'login', component: Login, canActivate: [guestGuard] },
  { path: 'patients', component: PatientGrid, canActivate: [authGuard] },
  { path: 'patients/new', component: PatientForm, canActivate: [authGuard] },
  { path: 'patients/:pid/edit', component: PatientForm, canActivate: [authGuard] },
  { path: '', pathMatch: 'full', redirectTo: 'patients' },
  { path: '**', redirectTo: 'patients' },
];
