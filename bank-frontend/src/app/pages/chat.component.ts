import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { BanqueApiService } from '../services/banque-api.service';

interface Message {
  auteur: 'moi' | 'assistant';
  texte: string;
}

@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  template: `
    <div class="card">
      <h2>Assistant bancaire</h2>
      <p style="color: #52606d; margin-top: 0">
        Posez une question sur vos beneficiaires ou vos virements (consultation uniquement).
      </p>
      <div class="messages">
        @for (m of messages(); track $index) {
          <div class="bulle" [class.moi]="m.auteur === 'moi'">{{ m.texte }}</div>
        }
        @if (enCours()) { <div class="bulle">L'assistant reflechit...</div> }
      </div>
      <form class="saisie" (ngSubmit)="envoyer()">
        <input name="question" [(ngModel)]="question" placeholder="Ex : Quels sont les virements en attente ?"
               [disabled]="enCours()">
        <button type="submit" [disabled]="enCours() || !question.trim()">Envoyer</button>
      </form>
    </div>
  `,
  styles: [`
    .messages { display: flex; flex-direction: column; gap: 10px; min-height: 300px; max-height: 60vh;
                overflow-y: auto; padding: 12px; background: #f8fafc; border-radius: 8px; margin-bottom: 12px; }
    .bulle { max-width: 75%; padding: 10px 14px; border-radius: 12px; background: #e4e7eb; white-space: pre-wrap; }
    .bulle.moi { align-self: flex-end; background: #2563eb; color: #fff; }
    .saisie { display: flex; gap: 8px; }
    .saisie input { flex: 1; }
  `]
})
export class ChatComponent {

  private readonly api = inject(BanqueApiService);

  messages = signal<Message[]>([]);
  enCours = signal(false);
  question = '';

  envoyer(): void {
    const q = this.question.trim();
    if (!q) return;
    this.messages.update(m => [...m, { auteur: 'moi', texte: q }]);
    this.question = '';
    this.enCours.set(true);
    this.api.demander(q).subscribe({
      next: reponse => this.ajouterReponse(reponse),
      error: (e: HttpErrorResponse) => this.ajouterReponse('Erreur : ' + BanqueApiService.message(e))
    });
  }

  private ajouterReponse(texte: string): void {
    this.messages.update(m => [...m, { auteur: 'assistant', texte }]);
    this.enCours.set(false);
  }
}
