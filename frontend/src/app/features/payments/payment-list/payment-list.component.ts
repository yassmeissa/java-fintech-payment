import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { PaymentService, PaymentFilters } from '../../../core/services/payment.service';
import { MerchantService } from '../../../core/services/merchant.service';
import { PaymentResponse, PageResponse } from '../../../core/models/payment.model';
import { MerchantResponse } from '../../../core/models/merchant.model';

@Component({
  selector: 'app-payment-list',
  templateUrl: './payment-list.component.html',
  styleUrls: ['./payment-list.component.scss']
})
export class PaymentListComponent implements OnInit {
  payments: PaymentResponse[] = [];
  merchants: MerchantResponse[] = [];
  page: PageResponse<PaymentResponse> | null = null;

  loading = true;
  error = '';
  currentPage = 0;
  pageSize = 20;

  filterForm: FormGroup;

  readonly statuses = ['PENDING', 'SUCCESS', 'FAILED'];

  constructor(
    private paymentService: PaymentService,
    private merchantService: MerchantService,
    private fb: FormBuilder
  ) {
    this.filterForm = this.fb.group({
      status:     [''],
      merchantId: [''],
      from:       [''],
      to:         ['']
    });
  }

  ngOnInit(): void {
    this.merchantService.listActive().subscribe(m => this.merchants = m);
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';

    const { status, merchantId, from, to } = this.filterForm.value;
    const filters: PaymentFilters = {
      page: this.currentPage,
      size: this.pageSize,
      sort: 'createdAt,desc'
    };
    if (status)     filters.status = status;
    if (merchantId) filters.merchantId = +merchantId;
    if (from)       filters.from = new Date(from).toISOString();
    if (to)         filters.to   = new Date(to).toISOString();

    this.paymentService.list(filters).subscribe({
      next: (data) => {
        this.page = data;
        this.payments = data.content;
        this.loading = false;
      },
      error: (err: Error) => { this.error = err.message; this.loading = false; }
    });
  }

  applyFilters(): void {
    this.currentPage = 0;
    this.load();
  }

  resetFilters(): void {
    this.filterForm.reset();
    this.currentPage = 0;
    this.load();
  }

  goToPage(p: number): void {
    this.currentPage = p;
    this.load();
  }

  statusBadge(status: string): string {
    return status === 'SUCCESS' ? 'badge-success'
         : status === 'FAILED'  ? 'badge-danger'
         : 'badge-warning';
  }

  pages(): number[] {
    if (!this.page) return [];
    return Array.from({ length: this.page.totalPages }, (_, i) => i);
  }
}
