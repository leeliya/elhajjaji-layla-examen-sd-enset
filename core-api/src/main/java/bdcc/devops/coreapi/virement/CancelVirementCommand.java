package bdcc.devops.coreapi.virement;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CancelVirementCommand(@TargetAggregateIdentifier String id) {}