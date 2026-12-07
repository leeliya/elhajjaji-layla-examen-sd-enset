package bdcc.devops.coreapi.virement;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record ExecuteVirementCommand(@TargetAggregateIdentifier String id) {}