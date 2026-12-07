package bdcc.devops.virementservice.queries.dto;

import bdcc.devops.virementservice.queries.entities.Virement;

import java.util.List;

/**
 * Enveloppe de reponse pour les requetes qui renvoient plusieurs virements.
 * Une List nue perd le type de ses elements quand Axon Server la serialise en JSON
 * (effacement des generiques) ; ici le type est porte par le champ, Jackson le retrouve.
 */
public record VirementsResponse(List<Virement> virements) {}
