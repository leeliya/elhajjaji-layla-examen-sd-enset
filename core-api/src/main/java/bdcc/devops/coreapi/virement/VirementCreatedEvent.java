package bdcc.devops.coreapi.virement;

import java.time.LocalDateTime;

public record VirementCreatedEvent(
        String id, String beneficiaireId, String ribSource, double montant,
        String description, LocalDateTime date, TypeVirement type, StatutVirement statut) {}