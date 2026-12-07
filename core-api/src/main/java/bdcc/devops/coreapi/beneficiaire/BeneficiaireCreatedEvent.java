package bdcc.devops.coreapi.beneficiaire;

public record BeneficiaireCreatedEvent(
        String id, String nom, String prenom, String rib, TypePersonne type) {}
