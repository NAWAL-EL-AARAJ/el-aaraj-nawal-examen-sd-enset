export type TypePersonne = 'PHYSIQUE' | 'MORALE';

export interface Beneficiary {
  id: string;
  nom: string;
  prenom: string;
  rib: string;
  type: TypePersonne;
}

export interface CreateBeneficiaryRequest {
  nom: string;
  prenom: string;
  rib: string;
  type: TypePersonne;
}
