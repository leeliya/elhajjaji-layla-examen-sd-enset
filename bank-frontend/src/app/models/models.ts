export type TypePersonne = 'PHYSIQUE' | 'MORALE';
export type TypeVirement = 'NORMAL' | 'INSTANTANE';
export type StatutVirement = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface Beneficiaire {
  id: string;
  nom: string;
  prenom: string;
  rib: string;
  type: TypePersonne;
}

export interface BeneficiaireRequest {
  nom: string;
  prenom: string;
  rib: string;
  type: TypePersonne;
}

export interface Virement {
  id: string;
  beneficiaireId: string;
  ribSource: string;
  montant: number;
  description: string;
  date: string;
  type: TypeVirement;
  statut: StatutVirement;
  motif?: string | null;
}

export interface VirementRequest {
  beneficiaireId: string;
  ribSource: string;
  montant: number;
  description: string;
  type: TypeVirement;
}
