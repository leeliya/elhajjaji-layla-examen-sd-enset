package bdcc.devops.virementservice.queries.mcp;

import bdcc.devops.coreapi.virement.*;
import bdcc.devops.virementservice.queries.dto.VirementsResponse;
import bdcc.devops.virementservice.queries.entities.Virement;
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
public class VirementMcpTools {

    private final QueryGateway queryGateway;

    @Tool(description = "Retourne la liste de tous les virements (id, beneficiaireId, RIB source, "
            + "montant en DH, description, date, type NORMAL ou INSTANTANE, "
            + "statut PENDING, EXECUTED, REJECTED ou CANCELED)")
    public List<Virement> listerVirements() {
        return queryGateway.query(new GetAllVirementsQuery(),
                ResponseTypes.instanceOf(VirementsResponse.class)).join().virements();
    }

    @Tool(description = "Retourne un virement a partir de son identifiant")
    public Virement virementParId(
            @ToolParam(description = "Identifiant du virement") String id) {
        return queryGateway.query(new GetVirementByIdQuery(id),
                ResponseTypes.instanceOf(Virement.class)).join();
    }

    @Tool(description = "Retourne tous les virements recus par un beneficiaire donne")
    public List<Virement> virementsParBeneficiaire(
            @ToolParam(description = "Identifiant du beneficiaire") String beneficiaireId) {
        return queryGateway.query(new GetVirementsByBeneficiaireQuery(beneficiaireId),
                ResponseTypes.instanceOf(VirementsResponse.class)).join().virements();
    }

    @Tool(description = "Retourne les virements ayant un statut donne")
    public List<Virement> virementsParStatut(
            @ToolParam(description = "Statut : PENDING, EXECUTED, REJECTED ou CANCELED") StatutVirement statut) {
        return listerVirements().stream().filter(v -> v.getStatut() == statut).toList();
    }
}
