package bdcc.devops.beneficiaireservice.queries.dto;

import bdcc.devops.beneficiaireservice.queries.entities.Beneficiaire;

import java.util.List;

/**
 * Enveloppe de reponse pour les requetes qui renvoient plusieurs beneficiaires.
 * Une List nue perd le type de ses elements quand Axon Server la serialise en JSON
 * (effacement des generiques) ; ici le type est porte par le champ, Jackson le retrouve.
 */
public record BeneficiairesResponse(List<Beneficiaire> beneficiaires) {}
