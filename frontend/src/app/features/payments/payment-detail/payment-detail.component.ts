import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { PaymentService } from '../../../core/services/payment.service';
import { PaymentResponse } from '../../../core/models/payment.model';

@Component({
  selector: 'app-payment-detail',
  templateUrl: './payment-detail.component.html',
  styleUrls: ['./payment-detail.component.scss']
})
export class PaymentDetailComponent implements OnInit {
  payment: PaymentResponse | null = null;
  loading = true;
  error = '';

  constructor(
    private route: ActivatedRoute,
    private paymentService: PaymentService
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.paymentService.getById(id).subscribe({
      next: (data) => { this.payment = data; this.loading = false; },
      error: (err: Error) => { this.error = err.message; this.loading = false; }
    });
  }

  statusBadge(status: string): string {
    return status === 'SUCCESS' ? 'badge-success'
         : status === 'FAILED'  ? 'badge-danger'
         : 'badge-warning';
  }
}
