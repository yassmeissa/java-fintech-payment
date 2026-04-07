export interface MerchantRequest {
  name: string;
  description?: string;
  email: string;
  phone?: string;
}

export interface MerchantResponse {
  id: number;
  name: string;
  description: string;
  email: string;
  phone: string;
  active: boolean;
  createdAt: string;
}
