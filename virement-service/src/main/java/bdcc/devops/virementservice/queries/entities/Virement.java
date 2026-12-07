package bdcc.devops.virementservice.queries.entities;

import bdcc.devops.coreapi.virement.StatutVirement;
import bdcc.devops.coreapi.virement.TypeVirement;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Virement {
    @Id
    private String id;
    private String beneficiaireId;
    private String ribSource;
    private double montant;
    private String description;
    private LocalDateTime date;
    @Enumerated(EnumType.STRING)
    private TypeVirement type;
    @Enumerated(EnumType.STRING)
    private StatutVirement statut;
    private String motif;
}
