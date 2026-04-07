import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

// Interceptors
import { JwtInterceptor } from './core/interceptors/jwt.interceptor';
import { ErrorInterceptor } from './core/interceptors/error.interceptor';

// Shared
import { NavbarComponent } from './shared/navbar/navbar.component';

// Auth
import { LoginComponent } from './features/auth/login/login.component';
import { RegisterComponent } from './features/auth/register/register.component';

// Dashboard
import { DashboardComponent } from './features/dashboard/dashboard.component';

// Payments
import { PaymentListComponent } from './features/payments/payment-list/payment-list.component';
import { PaymentDetailComponent } from './features/payments/payment-detail/payment-detail.component';
import { PaymentCreateComponent } from './features/payments/payment-create/payment-create.component';

// Merchants
import { MerchantListComponent } from './features/merchants/merchant-list/merchant-list.component';
import { MerchantFormComponent } from './features/merchants/merchant-form/merchant-form.component';

@NgModule({
  declarations: [
    AppComponent,
    NavbarComponent,
    LoginComponent,
    RegisterComponent,
    DashboardComponent,
    PaymentListComponent,
    PaymentDetailComponent,
    PaymentCreateComponent,
    MerchantListComponent,
    MerchantFormComponent,
  ],
  imports: [
    BrowserModule,
    BrowserAnimationsModule,
    HttpClientModule,
    ReactiveFormsModule,
    FormsModule,
    AppRoutingModule,
  ],
  providers: [
    { provide: HTTP_INTERCEPTORS, useClass: JwtInterceptor,   multi: true },
    { provide: HTTP_INTERCEPTORS, useClass: ErrorInterceptor, multi: true },
  ],
  bootstrap: [AppComponent],
})
export class AppModule {}
