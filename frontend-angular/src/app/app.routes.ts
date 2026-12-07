import { Routes } from '@angular/router';
import { BeneficiariesPage } from './pages/beneficiaries/beneficiaries';
import { ChatPage } from './pages/chat/chat';
import { TransfersPage } from './pages/transfers/transfers';

export const routes: Routes = [
  { path: '', redirectTo: 'beneficiaires', pathMatch: 'full' },
  { path: 'beneficiaires', component: BeneficiariesPage, title: 'Bénéficiaires' },
  { path: 'virements', component: TransfersPage, title: 'Virements' },
  { path: 'assistant', component: ChatPage, title: 'Assistant IA' },
  { path: '**', redirectTo: 'beneficiaires' },
];
