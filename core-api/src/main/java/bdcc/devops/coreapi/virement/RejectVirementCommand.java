package bdcc.devops.coreapi.virement;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record RejectVirementCommand(@TargetAggregateIdentifier String id, String motif) {}