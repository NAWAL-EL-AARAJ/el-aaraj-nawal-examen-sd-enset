import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ChatService {
  private http = inject(HttpClient);
  private baseUrl = environment.gatewayUrl;

  ask(query: string, conversationId = 'angular'): Observable<string> {
    const params = new HttpParams().set('query', query).set('conversationId', conversationId);
    return this.http.get(`${this.baseUrl}/chat`, { params, responseType: 'text' });
  }
}
