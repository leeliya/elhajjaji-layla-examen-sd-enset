package bdcc.devops.beneficiaireservice.queries.entities;

import bdcc.devops.coreapi.beneficiaire.TypePersonne;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Beneficiaire {
    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    @Enumerated(EnumType.STRING)
    private TypePersonne type;
}
