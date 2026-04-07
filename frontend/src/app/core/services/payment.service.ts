import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { PaymentRequest, PaymentResponse, PageResponse } from '../models/payment.model';
import { ApiResponse } from '../models/api-response.model';

export interface PaymentFilters {
  status?: string;
  merchantId?: number;
  from?: string;
  to?: string;
  page?: number;
  size?: number;
  sort?: string;
}

@Injectable({ providedIn: 'root' })
export class PaymentService {
  private readonly base = `${environment.apiUrl}/payments`;

  constructor(private http: HttpClient) {}

  create(request: PaymentRequest): Observable<PaymentResponse> {
    return this.http
      .post<ApiResponse<PaymentResponse>>(this.base, request)
      .pipe(map(r => r.data));
  }

  list(filters: PaymentFilters = {}): Observable<PageResponse<PaymentResponse>> {
    let params = new HttpParams();
    if (filters.status)     params = params.set('status', filters.status);
    if (filters.merchantId) params = params.set('merchantId', filters.merchantId);
    if (filters.from)       params = params.set('from', filters.from);
    if (filters.to)         params = params.set('to', filters.to);
    params = params.set('page', filters.page ?? 0);
    params = params.set('size', filters.size ?? 20);
    if (filters.sort)       params = params.set('sort', filters.sort);

    return this.http
      .get<ApiResponse<PageResponse<PaymentResponse>>>(this.base, { params })
      .pipe(map(r => r.data));
  }

  getById(id: number): Observable<PaymentResponse> {
    return this.http
      .get<ApiResponse<PaymentResponse>>(`${this.base}/${id}`)
      .pipe(map(r => r.data));
  }

  getByReference(ref: string): Observable<PaymentResponse> {
    return this.http
      .get<ApiResponse<PaymentResponse>>(`${this.base}/reference/${ref}`)
      .pipe(map(r => r.data));
  }
}
