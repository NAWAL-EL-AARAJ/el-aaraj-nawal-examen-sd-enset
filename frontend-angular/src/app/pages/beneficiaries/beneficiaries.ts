import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Beneficiary, CreateBeneficiaryRequest } from '../../models/beneficiary.model';
import { BeneficiaryService } from '../../services/beneficiary.service';
import { errorMessage } from '../../services/error-message';

@Component({
  selector: 'app-beneficiaries',
  imports: [FormsModule],
  templateUrl: './beneficiaries.html',
})
export class BeneficiariesPage implements OnInit {
  private beneficiaryService = inject(BeneficiaryService);

  beneficiaries = signal<Beneficiary[]>([]);
  loading = signal(false);
  saving = signal(false);
  error = signal<string | null>(null);
  success = signal<string | null>(null);

  form: CreateBeneficiaryRequest = this.emptyForm();

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.beneficiaryService.getAll().subscribe({
      next: (data) => {
        this.beneficiaries.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }

  create(): void {
    this.error.set(null);
    this.success.set(null);
    this.saving.set(true);
    this.beneficiaryService.create(this.form).subscribe({
      next: (id) => {
        this.saving.set(false);
        this.success.set(`Bénéficiaire créé (id : ${id})`);
        this.form = this.emptyForm();
        // Coherence eventuelle CQRS : la projection est mise a jour de facon asynchrone
        setTimeout(() => this.load(), 500);
      },
      error: (err) => {
        this.saving.set(false);
        this.error.set(errorMessage(err));
      },
    });
  }

  private emptyForm(): CreateBeneficiaryRequest {
    return { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' };
  }
}
