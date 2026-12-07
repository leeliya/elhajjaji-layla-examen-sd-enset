package bdcc.devops.coreapi.virement;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import java.time.LocalDateTime;

public record CreateVirementCommand(
        @TargetAggregateIdentifier String id,
        String beneficiaireId, String ribSource, double montant,
        String description, LocalDateTime date, TypeVirement type) {}