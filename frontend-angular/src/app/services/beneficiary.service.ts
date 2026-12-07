import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Beneficiary, CreateBeneficiaryRequest } from '../models/beneficiary.model';

@Injectable({ providedIn: 'root' })
export class BeneficiaryService {
  private http = inject(HttpClient);
  private baseUrl = environment.gatewayUrl;

  getAll(): Observable<Beneficiary[]> {
    return this.http.get<Beneficiary[]>(`${this.baseUrl}/query/beneficiaries/all`);
  }

  getById(id: string): Observable<Beneficiary> {
    return this.http.get<Beneficiary>(`${this.baseUrl}/query/beneficiaries/${id}`);
  }

  /** Renvoie l'id du beneficiaire cree (texte brut). */
  create(request: CreateBeneficiaryRequest): Observable<string> {
    return this.http.post(`${this.baseUrl}/commands/beneficiaries/create`, request, { responseType: 'text' });
  }
}
