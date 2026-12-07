package bdcc.devops.beneficiaireservice.queries.repositories;

import bdcc.devops.beneficiaireservice.queries.entities.Beneficiaire;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaireRepository extends JpaRepository<Beneficiaire, String> {}
