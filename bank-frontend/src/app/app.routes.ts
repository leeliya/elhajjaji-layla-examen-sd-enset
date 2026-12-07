import { Routes } from '@angular/router';
import { BeneficiairesComponent } from './pages/beneficiaires.component';
import { VirementsComponent } from './pages/virements.component';
import { ChatComponent } from './pages/chat.component';

export const routes: Routes = [
  { path: '', redirectTo: 'beneficiaires', pathMatch: 'full' },
  { path: 'beneficiaires', component: BeneficiairesComponent },
  { path: 'virements', component: VirementsComponent },
  { path: 'assistant', component: ChatComponent },
  { path: '**', redirectTo: 'beneficiaires' }
];
