package bdcc.devops.virementservice.queries.handlers;

import bdcc.devops.coreapi.virement.*;
import bdcc.devops.virementservice.queries.dto.VirementsResponse;
import bdcc.devops.virementservice.queries.entities.Virement;
import bdcc.devops.virementservice.queries.repositories.VirementRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@Slf4j
public class VirementEventHandler {

    private final VirementRepository repository;

    // Projection : les evenements alimentent la base de lecture
    @EventHandler
    public void on(VirementCreatedEvent event) {
        log.info("VirementCreatedEvent recu : {}", event.id());
        repository.save(Virement.builder()
                .id(event.id()).beneficiaireId(event.beneficiaireId())
                .ribSource(event.ribSource()).montant(event.montant())
                .description(event.description()).date(event.date())
                .type(event.type()).statut(event.statut()).build());
    }

    @EventHandler
    public void on(VirementStatutChangedEvent event) {
        log.info("Virement {} : {} -> {}", event.id(), event.ancienStatut(), event.nouveauStatut());
        Virement v = repository.findById(event.id()).orElseThrow();
        v.setStatut(event.nouveauStatut());
        v.setMotif(event.motif());
        repository.save(v);
    }

    @QueryHandler
    public VirementsResponse handle(GetAllVirementsQuery query) {
        return new VirementsResponse(repository.findAll());
    }

    @QueryHandler
    public Virement handle(GetVirementByIdQuery query) {
        return repository.findById(query.id())
                .orElseThrow(() -> new RuntimeException("Virement introuvable : " + query.id()));
    }

    @QueryHandler
    public VirementsResponse handle(GetVirementsByBeneficiaireQuery query) {
        return new VirementsResponse(repository.findByBeneficiaireId(query.beneficiaireId()));
    }
}
