package bdcc.devops.coreapi.beneficiaire;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateBeneficiaireCommand(
        @TargetAggregateIdentifier String id,
        String nom, String prenom, String rib, TypePersonne type) {}
