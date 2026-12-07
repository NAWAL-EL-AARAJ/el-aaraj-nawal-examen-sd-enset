export type TransferType = 'NORMAL' | 'INSTANTANE';
export type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface Transfer {
  id: string;
  beneficiaryId: string;
  ribSource: string;
  montant: number;
  description: string;
  date: string;
  type: TransferType;
  status: TransferStatus;
}

export interface CreateTransferRequest {
  beneficiaryId: string;
  ribSource: string;
  montant: number;
  description: string;
  type: TransferType;
}
