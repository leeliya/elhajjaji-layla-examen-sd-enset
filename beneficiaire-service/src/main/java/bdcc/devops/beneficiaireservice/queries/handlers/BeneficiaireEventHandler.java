package bdcc.devops.beneficiaireservice.queries.handlers;

import bdcc.devops.beneficiaireservice.queries.dto.BeneficiairesResponse;
import bdcc.devops.beneficiaireservice.queries.entities.Beneficiaire;
import bdcc.devops.beneficiaireservice.queries.repositories.BeneficiaireRepository;
import bdcc.devops.coreapi.beneficiaire.*;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@Slf4j
public class BeneficiaireEventHandler {

    private final BeneficiaireRepository repository;

    // Projection : les evenements alimentent la base de lecture
    @EventHandler
    public void on(BeneficiaireCreatedEvent event) {
        log.info("BeneficiaireCreatedEvent recu : {}", event.id());
        repository.save(Beneficiaire.builder()
                .id(event.id()).nom(event.nom()).prenom(event.prenom())
                .rib(event.rib()).type(event.type()).build());
    }

    @EventHandler
    public void on(BeneficiaireUpdatedEvent event) {
        Beneficiaire b = repository.findById(event.id()).orElseThrow();
        b.setNom(event.nom());
        b.setPrenom(event.prenom());
        b.setRib(event.rib());
        b.setType(event.type());
        repository.save(b);
    }

    @QueryHandler
    public BeneficiairesResponse handle(GetAllBeneficiairesQuery query) {
        return new BeneficiairesResponse(repository.findAll());
    }

    @QueryHandler
    public Beneficiaire handle(GetBeneficiaireByIdQuery query) {
        return repository.findById(query.id())
                .orElseThrow(() -> new RuntimeException("Beneficiaire introuvable : " + query.id()));
    }
}
