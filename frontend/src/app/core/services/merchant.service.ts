import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { MerchantRequest, MerchantResponse } from '../models/merchant.model';
import { PageResponse } from '../models/payment.model';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class MerchantService {
  private readonly base = `${environment.apiUrl}/merchants`;

  constructor(private http: HttpClient) {}

  create(request: MerchantRequest): Observable<MerchantResponse> {
    return this.http
      .post<ApiResponse<MerchantResponse>>(this.base, request)
      .pipe(map(r => r.data));
  }

  list(page = 0, size = 20): Observable<PageResponse<MerchantResponse>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http
      .get<ApiResponse<PageResponse<MerchantResponse>>>(this.base, { params })
      .pipe(map(r => r.data));
  }

  listActive(): Observable<MerchantResponse[]> {
    return this.http
      .get<ApiResponse<MerchantResponse[]>>(`${this.base}/active`)
      .pipe(map(r => r.data));
  }

  getById(id: number): Observable<MerchantResponse> {
    return this.http
      .get<ApiResponse<MerchantResponse>>(`${this.base}/${id}`)
      .pipe(map(r => r.data));
  }

  update(id: number, request: MerchantRequest): Observable<MerchantResponse> {
    return this.http
      .put<ApiResponse<MerchantResponse>>(`${this.base}/${id}`, request)
      .pipe(map(r => r.data));
  }

  delete(id: number): Observable<void> {
    return this.http
      .delete<ApiResponse<void>>(`${this.base}/${id}`)
      .pipe(map(() => void 0));
  }
}
