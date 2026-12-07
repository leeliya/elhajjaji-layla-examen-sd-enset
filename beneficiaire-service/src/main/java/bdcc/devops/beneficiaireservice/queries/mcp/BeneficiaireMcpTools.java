package bdcc.devops.beneficiaireservice.queries.mcp;

import bdcc.devops.beneficiaireservice.queries.dto.BeneficiairesResponse;
import bdcc.devops.beneficiaireservice.queries.entities.Beneficiaire;
import bdcc.devops.coreapi.beneficiaire.GetAllBeneficiairesQuery;
import bdcc.devops.coreapi.beneficiaire.GetBeneficiaireByIdQuery;
import lombok.AllArgsConstructor;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Tools MCP : uniquement la partie lecture (QueryGateway), jamais de commande. */
@Component
@AllArgsConstructor
public class BeneficiaireMcpTools {

    private final QueryGateway queryGateway;

    @Tool(description = "Retourne la liste de tous les beneficiaires de la banque "
            + "(id, nom, prenom, RIB, type de personne PHYSIQUE ou MORALE)")
    public List<Beneficiaire> listerBeneficiaires() {
        return queryGateway.query(new GetAllBeneficiairesQuery(),
                ResponseTypes.instanceOf(BeneficiairesResponse.class)).join().beneficiaires();
    }

    @Tool(description = "Retourne un beneficiaire a partir de son identifiant")
    public Beneficiaire beneficiaireParId(
            @ToolParam(description = "Identifiant du beneficiaire") String id) {
        return queryGateway.query(new GetBeneficiaireByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiaire.class)).join();
    }
}
