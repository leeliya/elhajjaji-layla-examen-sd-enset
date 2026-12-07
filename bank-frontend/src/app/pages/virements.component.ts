import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BanqueApiService } from '../services/banque-api.service';
import { Beneficiaire, StatutVirement, Virement, VirementRequest } from '../models/models';

@Component({
  selector: 'app-virements',
  imports: [FormsModule, DatePipe, DecimalPipe],
  template: `
    <div class="card">
      <h2>Nouveau virement</h2>
      @if (erreur()) { <div class="alert error">{{ erreur() }}</div> }
      @if (succes()) { <div class="alert success">{{ succes() }}</div> }
      <form class="form-grid" (ngSubmit)="creer()">
        <label>Beneficiaire
          <select name="beneficiaireId" [(ngModel)]="form.beneficiaireId" required>
            <option value="" disabled>-- choisir --</option>
            @for (b of beneficiaires(); track b.id) {
              <option [value]="b.id">{{ b.nom }} {{ b.prenom }}</option>
            }
          </select>
        </label>
        <label>RIB du compte debite <input name="ribSource" [(ngModel)]="form.ribSource" maxlength="24" required></label>
        <label>Montant (DH, &gt; 100) <input name="montant" type="number" min="101" [(ngModel)]="form.montant" required></label>
        <label>Description <input name="description" [(ngModel)]="form.description"></label>
        <label>Type
          <select name="type" [(ngModel)]="form.type">
            <option value="NORMAL">Normal</option>
            <option value="INSTANTANE">Instantane</option>
          </select>
        </label>
        <div><button type="submit">Envoyer</button></div>
      </form>
    </div>

    <div class="card">
      <h2>Virements ({{ virementsFiltres().length }})</h2>
      <label style="max-width: 220px; margin-bottom: 12px">Filtrer par statut
        <select [ngModel]="filtre()" (ngModelChange)="filtre.set($event)">
          <option value="">Tous</option>
          <option value="PENDING">PENDING</option>
          <option value="EXECUTED">EXECUTED</option>
          <option value="REJECTED">REJECTED</option>
          <option value="CANCELED">CANCELED</option>
        </select>
      </label>
      <table>
        <thead>
          <tr><th>Date</th><th>Beneficiaire</th><th>Montant</th><th>Type</th><th>Description</th><th>Statut</th><th>Actions</th></tr>
        </thead>
        <tbody>
          @for (v of virementsFiltres(); track v.id) {
            <tr>
              <td>{{ v.date | date:'dd/MM/yyyy HH:mm' }}</td>
              <td>{{ nomBeneficiaire(v.beneficiaireId) }}</td>
              <td>{{ v.montant | number:'1.2-2' }} DH</td>
              <td>{{ v.type }}</td>
              <td>{{ v.description }}</td>
              <td>
                <span class="badge" [class]="'badge ' + v.statut">{{ v.statut }}</span>
                @if (v.motif) { <div style="font-size: 12px; color: #52606d">{{ v.motif }}</div> }
              </td>
              <td>
                <!-- Seul un virement PENDING peut changer d'etat -->
                @if (v.statut === 'PENDING') {
                  <div class="actions">
                    <button class="success" (click)="executer(v)">Executer</button>
                    <button class="danger" (click)="rejeter(v)">Rejeter</button>
                    <button class="warning" (click)="annuler(v)">Annuler</button>
                  </div>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="7">Aucun virement.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `
})
export class VirementsComponent implements OnInit {

  private readonly api = inject(BanqueApiService);

  beneficiaires = signal<Beneficiaire[]>([]);
  virements = signal<Virement[]>([]);
  filtre = signal<StatutVirement | ''>('');
  virementsFiltres = computed(() => {
    const f = this.filtre();
    return f ? this.virements().filter(v => v.statut === f) : this.virements();
  });
  erreur = signal('');
  succes = signal('');
  form: VirementRequest = this.vide();

  ngOnInit(): void {
    this.api.getBeneficiaires().subscribe(data => this.beneficiaires.set(data));
    this.charger();
  }

  charger(): void {
    this.api.getVirements().subscribe({
      next: data => this.virements.set(data),
      error: (e: HttpErrorResponse) => this.erreur.set(BanqueApiService.message(e))
    });
  }

  nomBeneficiaire(id: string): string {
    const b = this.beneficiaires().find(x => x.id === id);
    return b ? `${b.nom} ${b.prenom}` : id;
  }

  creer(): void {
    this.executerAction(this.api.createVirement(this.form), 'Virement cree (statut PENDING).', true);
  }

  executer(v: Virement): void {
    this.executerAction(this.api.executerVirement(v.id), 'Virement execute.');
  }

  rejeter(v: Virement): void {
    const motif = prompt('Motif du rejet ?', 'Rejete par la banque');
    if (motif !== null) this.executerAction(this.api.rejeterVirement(v.id, motif), 'Virement rejete.');
  }

  annuler(v: Virement): void {
    this.executerAction(this.api.annulerVirement(v.id), 'Virement annule.');
  }

  private executerAction(action: Observable<string>, message: string, resetForm = false): void {
    this.erreur.set('');
    this.succes.set('');
    action.subscribe({
      next: () => {
        this.succes.set(message);
        if (resetForm) this.form = this.vide();
        // CQRS : la projection est mise a jour de facon asynchrone
        setTimeout(() => this.charger(), 500);
      },
      // Les regles metier (montant, solde, transitions interdites) remontent en 400 avec leur message
      error: (e: HttpErrorResponse) => this.erreur.set(BanqueApiService.message(e))
    });
  }

  private vide(): VirementRequest {
    return { beneficiaireId: '', ribSource: '', montant: 0, description: '', type: 'NORMAL' };
  }
}
