import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { Beneficiary } from '../../models/beneficiary.model';
import { CreateTransferRequest, Transfer, TransferStatus } from '../../models/transfer.model';
import { BeneficiaryService } from '../../services/beneficiary.service';
import { errorMessage } from '../../services/error-message';
import { TransferService } from '../../services/transfer.service';

@Component({
  selector: 'app-transfers',
  imports: [FormsModule, DatePipe, DecimalPipe],
  templateUrl: './transfers.html',
})
export class TransfersPage implements OnInit {
  private transferService = inject(TransferService);
  private beneficiaryService = inject(BeneficiaryService);

  transfers = signal<Transfer[]>([]);
  beneficiaries = signal<Beneficiary[]>([]);
  loading = signal(false);
  busy = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);

  /** id du beneficiaire -> "Nom Prenom" pour l'affichage dans le tableau */
  beneficiaryNames = computed(() => {
    const map = new Map<string, string>();
    for (const b of this.beneficiaries()) map.set(b.id, `${b.nom} ${b.prenom}`);
    return map;
  });

  form: CreateTransferRequest = this.emptyForm();

  readonly statusLabels: Record<TransferStatus, string> = {
    PENDING: 'En attente',
    EXECUTED: 'Exécuté',
    REJECTED: 'Rejeté',
    CANCELED: 'Annulé',
  };

  readonly statusClasses: Record<TransferStatus, string> = {
    PENDING: 'bg-warning text-dark',
    EXECUTED: 'bg-success',
    REJECTED: 'bg-danger',
    CANCELED: 'bg-secondary',
  };

  ngOnInit(): void {
    this.loadBeneficiaries();
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.transferService.getAll().subscribe({
      next: (data) => {
        this.transfers.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }

  loadBeneficiaries(): void {
    this.beneficiaryService.getAll().subscribe({
      next: (data) => this.beneficiaries.set(data),
      error: (err) => this.error.set(errorMessage(err)),
    });
  }

  create(): void {
    this.run(this.transferService.create(this.form), (id) => {
      this.form = this.emptyForm();
      return `Virement créé (id : ${id})`;
    });
  }

  execute(t: Transfer): void {
    this.run(this.transferService.execute(t.id), () => 'Virement exécuté');
  }

  reject(t: Transfer): void {
    const raison = window.prompt('Raison du rejet :', '');
    if (raison === null) return;
    this.run(this.transferService.reject(t.id, raison), () => 'Virement rejeté');
  }

  cancel(t: Transfer): void {
    if (!window.confirm('Annuler ce virement ?')) return;
    this.run(this.transferService.cancel(t.id), () => 'Virement annulé');
  }

  beneficiaryName(id: string): string {
    return this.beneficiaryNames().get(id) ?? id;
  }

  /** Envoie une commande, affiche le resultat puis recharge la liste apres 500 ms (coherence eventuelle CQRS). */
  private run(command: Observable<string>, onSuccess: (result: string) => string): void {
    this.error.set(null);
    this.success.set(null);
    this.busy.set(true);
    command.subscribe({
      next: (result) => {
        this.busy.set(false);
        this.success.set(onSuccess(result));
        setTimeout(() => this.load(), 500);
      },
      error: (err) => {
        this.busy.set(false);
        this.error.set(errorMessage(err));
        setTimeout(() => this.load(), 500);
      },
    });
  }

  private emptyForm(): CreateTransferRequest {
    return { beneficiaryId: '', ribSource: '', montant: 0, description: '', type: 'NORMAL' };
  }
}
