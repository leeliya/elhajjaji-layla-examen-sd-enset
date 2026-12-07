package bdcc.devops.coreapi.virement;

public record VirementStatutChangedEvent(
        String id, StatutVirement ancienStatut, StatutVirement nouveauStatut, String motif) {}