import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { PaymentService } from '../../../core/services/payment.service';
import { MerchantService } from '../../../core/services/merchant.service';
import { MerchantResponse } from '../../../core/models/merchant.model';

@Component({
  selector: 'app-payment-create',
  templateUrl: './payment-create.component.html',
  styleUrls: ['./payment-create.component.scss']
})
export class PaymentCreateComponent implements OnInit {
  form: FormGroup;
  merchants: MerchantResponse[] = [];
  loading = false;
  error = '';
  success = '';

  readonly currencies = ['USD', 'EUR', 'GBP', 'JPY', 'CAD', 'AUD'];

  constructor(
    private fb: FormBuilder,
    private paymentService: PaymentService,
    private merchantService: MerchantService,
    private router: Router
  ) {
    this.form = this.fb.group({
      amount:      ['', [Validators.required, Validators.min(0.01)]],
      currency:    ['USD', Validators.required],
      merchantId:  ['', Validators.required],
      description: ['']
    });
  }

  ngOnInit(): void {
    this.merchantService.listActive().subscribe(m => this.merchants = m);
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    this.loading = true;
    this.error = '';

    this.paymentService.create(this.form.value).subscribe({
      next: (p) => {
        this.success = `Payment ${p.referenceNumber} created! Processing in the background...`;
        setTimeout(() => this.router.navigate(['/payments', p.id]), 2000);
      },
      error: (err: Error) => { this.error = err.message; this.loading = false; }
    });
  }

  get amount()     { return this.form.get('amount')!; }
  get merchantId() { return this.form.get('merchantId')!; }
}
