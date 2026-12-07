package bdcc.devops.beneficiaireservice.commands.controllers;

import bdcc.devops.coreapi.beneficiaire.TypePersonne;

public record CreateBeneficiaireRequestDTO(String nom, String prenom, String rib, TypePersonne type) {}
