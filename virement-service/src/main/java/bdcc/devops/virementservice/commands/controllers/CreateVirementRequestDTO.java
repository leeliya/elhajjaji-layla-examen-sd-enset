package bdcc.devops.virementservice.commands.controllers;

import bdcc.devops.coreapi.virement.TypeVirement;

public record CreateVirementRequestDTO(
        String beneficiaireId, String ribSource, double montant,
        String description, TypeVirement type) {}
