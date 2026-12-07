package bdcc.devops.virementservice.commands.controllers;

import bdcc.devops.coreapi.virement.*;
import lombok.AllArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.Message;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/virements/commands")
@AllArgsConstructor
public class VirementCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<String> create(@RequestBody CreateVirementRequestDTO req) {
        return commandGateway.send(new CreateVirementCommand(
                UUID.randomUUID().toString(), req.beneficiaireId(), req.ribSource(),
                req.montant(), req.description(), LocalDateTime.now(), req.type()));
    }

    @PutMapping("/{id}/execute")
    public CompletableFuture<Void> execute(@PathVariable String id) {
        return commandGateway.send(new ExecuteVirementCommand(id));
    }

    @PutMapping("/{id}/reject")
    public CompletableFuture<Void> reject(@PathVariable String id,
                                          @RequestParam(defaultValue = "Rejete par la banque") String motif) {
        return commandGateway.send(new RejectVirementCommand(id, motif));
    }

    @PutMapping("/{id}/cancel")
    public CompletableFuture<Void> cancel(@PathVariable String id) {
        return commandGateway.send(new CancelVirementCommand(id));
    }

    // Event Sourcing : historique complet des evenements d'un virement
    @GetMapping("/events/{id}")
    public List<Object> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().<Object>map(Message::getPayload).toList();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
