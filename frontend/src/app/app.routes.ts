import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { LoginComponent } from './pages/login/login.component';
import { LayoutComponent } from './pages/layout/layout.component';
import { CustomersComponent } from './pages/customers/customers.component';
import { VehiclesComponent } from './pages/vehicles/vehicles.component';
import { RentalsComponent } from './pages/rentals/rentals.component';
import { ReportsComponent } from './pages/reports/reports.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [authGuard],
    children: [
      { path: 'rentas', component: RentalsComponent },
      { path: 'clientes', component: CustomersComponent },
      { path: 'vehiculos', component: VehiclesComponent },
      { path: 'reportes', component: ReportsComponent },
      { path: '', redirectTo: 'rentas', pathMatch: 'full' }
    ]
  },
  { path: '**', redirectTo: '' }
];
