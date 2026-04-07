import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { LoginComponent } from './features/auth/login/login.component';
import { RegisterComponent } from './features/auth/register/register.component';
import { DashboardComponent } from './features/dashboard/dashboard.component';
import { PaymentListComponent } from './features/payments/payment-list/payment-list.component';
import { PaymentDetailComponent } from './features/payments/payment-detail/payment-detail.component';
import { PaymentCreateComponent } from './features/payments/payment-create/payment-create.component';
import { MerchantListComponent } from './features/merchants/merchant-list/merchant-list.component';
import { MerchantFormComponent } from './features/merchants/merchant-form/merchant-form.component';

import { AuthGuard } from './core/guards/auth.guard';
import { AdminGuard } from './core/guards/admin.guard';

const routes: Routes = [
  // Public
  { path: 'login',    component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  // Protected: any authenticated user
  { path: 'payments',        component: PaymentListComponent,   canActivate: [AuthGuard] },
  { path: 'payments/new',    component: PaymentCreateComponent, canActivate: [AuthGuard] },
  { path: 'payments/:id',    component: PaymentDetailComponent, canActivate: [AuthGuard] },

  // Protected: ADMIN only
  { path: 'dashboard',       component: DashboardComponent,     canActivate: [AuthGuard, AdminGuard] },
  { path: 'merchants',       component: MerchantListComponent,  canActivate: [AuthGuard, AdminGuard] },
  { path: 'merchants/new',   component: MerchantFormComponent,  canActivate: [AuthGuard, AdminGuard] },
  { path: 'merchants/:id',   component: MerchantFormComponent,  canActivate: [AuthGuard, AdminGuard] },

  // Default redirect
  { path: '', redirectTo: '/payments', pathMatch: 'full' },
  { path: '**', redirectTo: '/payments' },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
