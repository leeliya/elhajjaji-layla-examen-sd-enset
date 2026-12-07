package bdcc.devops.virementservice.queries.controllers;

import bdcc.devops.coreapi.virement.*;
import bdcc.devops.virementservice.queries.dto.VirementsResponse;
import bdcc.devops.virementservice.queries.entities.Virement;
import lombok.AllArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/virements/queries")
@AllArgsConstructor
public class VirementQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/all")
    public List<Virement> all() {
        return queryGateway.query(new GetAllVirementsQuery(),
                ResponseTypes.instanceOf(VirementsResponse.class)).join().virements();
    }

    @GetMapping("/{id}")
    public Virement byId(@PathVariable String id) {
        return queryGateway.query(new GetVirementByIdQuery(id),
                ResponseTypes.instanceOf(Virement.class)).join();
    }

    @GetMapping("/beneficiaire/{beneficiaireId}")
    public List<Virement> byBeneficiaire(@PathVariable String beneficiaireId) {
        return queryGateway.query(new GetVirementsByBeneficiaireQuery(beneficiaireId),
                ResponseTypes.instanceOf(VirementsResponse.class)).join().virements();
    }
}
