package bdcc.devops.coreapi.beneficiaire;

public record BeneficiaireUpdatedEvent(
        String id, String nom, String prenom, String rib, TypePersonne type) {}
