package bdcc.devops.beneficiaireservice.commands.controllers;

import bdcc.devops.coreapi.beneficiaire.CreateBeneficiaireCommand;
import bdcc.devops.coreapi.beneficiaire.UpdateBeneficiaireCommand;
import lombok.AllArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.Message;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/beneficiaires/commands")
@AllArgsConstructor
public class BeneficiaireCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<String> create(@RequestBody CreateBeneficiaireRequestDTO req) {
        return commandGateway.send(new CreateBeneficiaireCommand(
                UUID.randomUUID().toString(), req.nom(), req.prenom(), req.rib(), req.type()));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<Void> update(@PathVariable String id,
                                          @RequestBody CreateBeneficiaireRequestDTO req) {
        return commandGateway.send(new UpdateBeneficiaireCommand(
                id, req.nom(), req.prenom(), req.rib(), req.type()));
    }

    // Event Sourcing : historique complet des evenements d'un beneficiaire
    @GetMapping("/events/{id}")
    public List<Object> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().<Object>map(Message::getPayload).toList();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
