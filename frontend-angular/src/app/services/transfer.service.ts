import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CreateTransferRequest, Transfer } from '../models/transfer.model';

@Injectable({ providedIn: 'root' })
export class TransferService {
  private http = inject(HttpClient);
  private baseUrl = environment.gatewayUrl;

  getAll(): Observable<Transfer[]> {
    return this.http.get<Transfer[]>(`${this.baseUrl}/query/transfers/all`);
  }

  getByBeneficiary(beneficiaryId: string): Observable<Transfer[]> {
    return this.http.get<Transfer[]>(`${this.baseUrl}/query/transfers/beneficiary/${beneficiaryId}`);
  }

  /** Renvoie l'id du virement cree (texte brut). */
  create(request: CreateTransferRequest): Observable<string> {
    return this.http.post(`${this.baseUrl}/commands/transfers/create`, request, { responseType: 'text' });
  }

  execute(id: string): Observable<string> {
    return this.http.put(`${this.baseUrl}/commands/transfers/${id}/execute`, null, { responseType: 'text' });
  }

  reject(id: string, raison: string): Observable<string> {
    return this.http.put(`${this.baseUrl}/commands/transfers/${id}/reject`, { raison }, { responseType: 'text' });
  }

  cancel(id: string): Observable<string> {
    return this.http.put(`${this.baseUrl}/commands/transfers/${id}/cancel`, null, { responseType: 'text' });
  }
}
