export type PaymentStatus = 'PENDING' | 'SUCCESS' | 'FAILED';

export interface PaymentRequest {
  amount: number;
  currency: string;
  merchantId: number;
  description?: string;
}

export interface PaymentResponse {
  id: number;
  amount: number;
  currency: string;
  status: PaymentStatus;
  description: string;
  referenceNumber: string;
  merchantId: number;
  merchantName: string;
  userId: number;
  userEmail: string;
  createdAt: string;
  updatedAt: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;        // current page (0-based)
  size: number;
  first: boolean;
  last: boolean;
}
