import { Component, OnInit } from '@angular/core';
import { MerchantService } from '../../../core/services/merchant.service';
import { MerchantResponse } from '../../../core/models/merchant.model';
import { PageResponse } from '../../../core/models/payment.model';

@Component({
  selector: 'app-merchant-list',
  templateUrl: './merchant-list.component.html',
  styleUrls: ['./merchant-list.component.scss']
})
export class MerchantListComponent implements OnInit {
  merchants: MerchantResponse[] = [];
  page: PageResponse<MerchantResponse> | null = null;
  loading = true;
  error = '';
  currentPage = 0;

  constructor(private merchantService: MerchantService) {}

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading = true;
    this.merchantService.list(this.currentPage).subscribe({
      next: (data) => { this.page = data; this.merchants = data.content; this.loading = false; },
      error: (err: Error) => { this.error = err.message; this.loading = false; }
    });
  }

  delete(id: number): void {
    if (!confirm('Deactivate this merchant?')) return;
    this.merchantService.delete(id).subscribe({
      next: () => this.load(),
      error: (err: Error) => this.error = err.message
    });
  }

  goToPage(p: number): void { this.currentPage = p; this.load(); }
  pages(): number[] { return this.page ? Array.from({ length: this.page.totalPages }, (_, i) => i) : []; }
}
