package bdcc.devops.virementservice.queries.repositories;

import bdcc.devops.virementservice.queries.entities.Virement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VirementRepository extends JpaRepository<Virement, String> {
    List<Virement> findByBeneficiaireId(String beneficiaireId);
}
