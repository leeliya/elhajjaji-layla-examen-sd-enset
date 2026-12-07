package bdcc.devops.beneficiaireservice.queries.controllers;

import bdcc.devops.beneficiaireservice.queries.dto.BeneficiairesResponse;
import bdcc.devops.beneficiaireservice.queries.entities.Beneficiaire;
import bdcc.devops.coreapi.beneficiaire.GetAllBeneficiairesQuery;
import bdcc.devops.coreapi.beneficiaire.GetBeneficiaireByIdQuery;
import lombok.AllArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiaires/queries")
@AllArgsConstructor
public class BeneficiaireQueryController {

    private final QueryGateway queryGateway;

    @GetMapping("/all")
    public List<Beneficiaire> all() {
        return queryGateway.query(new GetAllBeneficiairesQuery(),
                ResponseTypes.instanceOf(BeneficiairesResponse.class)).join().beneficiaires();
    }

    @GetMapping("/{id}")
    public Beneficiaire byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaireByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiaire.class)).join();
    }
}
