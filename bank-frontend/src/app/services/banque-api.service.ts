import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Beneficiaire, BeneficiaireRequest, Virement, VirementRequest } from '../models/models';

/**
 * Toutes les requetes passent par la gateway via le prefixe /api :
 *  - en dev : proxy.conf.json redirige /api vers http://localhost:8888
 *  - en Docker : nginx redirige /api vers gateway-service:8888
 */
@Injectable({ providedIn: 'root' })
export class BanqueApiService {

  private readonly http = inject(HttpClient);
  private readonly api = '/api';

  // ---------- Beneficiaires ----------

  getBeneficiaires(): Observable<Beneficiaire[]> {
    return this.http.get<Beneficiaire[]>(`${this.api}/beneficiaires/queries/all`);
  }

  createBeneficiaire(req: BeneficiaireRequest): Observable<string> {
    return this.http.post(`${this.api}/beneficiaires/commands/create`, req, { responseType: 'text' });
  }

  updateBeneficiaire(id: string, req: BeneficiaireRequest): Observable<string> {
    return this.http.put(`${this.api}/beneficiaires/commands/update/${id}`, req, { responseType: 'text' });
  }

  // ---------- Virements ----------

  getVirements(): Observable<Virement[]> {
    return this.http.get<Virement[]>(`${this.api}/virements/queries/all`);
  }

  createVirement(req: VirementRequest): Observable<string> {
    return this.http.post(`${this.api}/virements/commands/create`, req, { responseType: 'text' });
  }

  executerVirement(id: string): Observable<string> {
    return this.http.put(`${this.api}/virements/commands/${id}/execute`, null, { responseType: 'text' });
  }

  rejeterVirement(id: string, motif: string): Observable<string> {
    return this.http.put(`${this.api}/virements/commands/${id}/reject`, null,
      { params: { motif }, responseType: 'text' });
  }

  annulerVirement(id: string): Observable<string> {
    return this.http.put(`${this.api}/virements/commands/${id}/cancel`, null, { responseType: 'text' });
  }

  // ---------- Assistant ----------

  demander(question: string): Observable<string> {
    return this.http.get(`${this.api}/chat/ask`, { params: { question }, responseType: 'text' });
  }

  /** Message lisible a partir d'une erreur HTTP (le backend renvoie le message metier en texte). */
  static message(err: HttpErrorResponse): string {
    if (typeof err.error === 'string' && err.error.length > 0) return err.error;
    return err.message;
  }
}
