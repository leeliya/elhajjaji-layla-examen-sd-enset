import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { BanqueApiService } from '../services/banque-api.service';
import { Beneficiaire, BeneficiaireRequest } from '../models/models';

@Component({
  selector: 'app-beneficiaires',
  imports: [FormsModule],
  template: `
    <div class="card">
      <h2>{{ editionId ? 'Modifier le beneficiaire' : 'Nouveau beneficiaire' }}</h2>
      @if (erreur()) { <div class="alert error">{{ erreur() }}</div> }
      @if (succes()) { <div class="alert success">{{ succes() }}</div> }
      <form class="form-grid" (ngSubmit)="enregistrer()">
        <label>Nom <input name="nom" [(ngModel)]="form.nom" required></label>
        <label>Prenom <input name="prenom" [(ngModel)]="form.prenom"></label>
        <label>RIB (24 chiffres) <input name="rib" [(ngModel)]="form.rib" maxlength="24" required></label>
        <label>Type
          <select name="type" [(ngModel)]="form.type">
            <option value="PHYSIQUE">Personne physique</option>
            <option value="MORALE">Personne morale</option>
          </select>
        </label>
        <div class="actions">
          <button type="submit">{{ editionId ? 'Mettre a jour' : 'Ajouter' }}</button>
          @if (editionId) { <button type="button" class="secondary" (click)="reinitialiser()">Annuler</button> }
        </div>
      </form>
    </div>

    <div class="card">
      <h2>Beneficiaires ({{ beneficiaires().length }})</h2>
      <table>
        <thead><tr><th>Nom</th><th>Prenom</th><th>RIB</th><th>Type</th><th></th></tr></thead>
        <tbody>
          @for (b of beneficiaires(); track b.id) {
            <tr>
              <td>{{ b.nom }}</td>
              <td>{{ b.prenom }}</td>
              <td class="mono">{{ b.rib }}</td>
              <td>{{ b.type === 'PHYSIQUE' ? 'Physique' : 'Morale' }}</td>
              <td><button class="secondary" (click)="editer(b)">Modifier</button></td>
            </tr>
          } @empty {
            <tr><td colspan="5">Aucun beneficiaire.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `
})
export class BeneficiairesComponent implements OnInit {

  private readonly api = inject(BanqueApiService);

  beneficiaires = signal<Beneficiaire[]>([]);
  erreur = signal('');
  succes = signal('');
  editionId: string | null = null;
  form: BeneficiaireRequest = this.vide();

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.api.getBeneficiaires().subscribe({
      next: data => this.beneficiaires.set(data),
      error: (e: HttpErrorResponse) => this.erreur.set(BanqueApiService.message(e))
    });
  }

  enregistrer(): void {
    this.erreur.set('');
    this.succes.set('');
    const action = this.editionId
      ? this.api.updateBeneficiaire(this.editionId, this.form)
      : this.api.createBeneficiaire(this.form);
    action.subscribe({
      next: () => {
        this.succes.set(this.editionId ? 'Beneficiaire mis a jour.' : 'Beneficiaire cree.');
        this.reinitialiser();
        // CQRS : la base de lecture est mise a jour de facon asynchrone par les evenements
        setTimeout(() => this.charger(), 500);
      },
      error: (e: HttpErrorResponse) => this.erreur.set(BanqueApiService.message(e))
    });
  }

  editer(b: Beneficiaire): void {
    this.editionId = b.id;
    this.form = { nom: b.nom, prenom: b.prenom, rib: b.rib, type: b.type };
  }

  reinitialiser(): void {
    this.editionId = null;
    this.form = this.vide();
  }

  private vide(): BeneficiaireRequest {
    return { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' };
  }
}
