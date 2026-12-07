package bdcc.devops.beneficiaireservice.commands.aggregates;

import bdcc.devops.coreapi.beneficiaire.*;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor // requis par Axon pour reconstruire l'agregat a partir des evenements
public class BeneficiaireAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne type;

    // Decision : on verifie les regles metier, puis on emet l'evenement
    @CommandHandler
    public BeneficiaireAggregate(CreateBeneficiaireCommand cmd) {
        verifierRegles(cmd.nom(), cmd.rib(), cmd.type());
        AggregateLifecycle.apply(new BeneficiaireCreatedEvent(
                cmd.id(), cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type()));
    }

    // Evolution : l'etat n'est modifie qu'ici (Event Sourcing)
    @EventSourcingHandler
    public void on(BeneficiaireCreatedEvent event) {
        this.id = event.id();
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    @CommandHandler
    public void handle(UpdateBeneficiaireCommand cmd) {
        verifierRegles(cmd.nom(), cmd.rib(), cmd.type());
        AggregateLifecycle.apply(new BeneficiaireUpdatedEvent(
                cmd.id(), cmd.nom(), cmd.prenom(), cmd.rib(), cmd.type()));
    }

    @EventSourcingHandler
    public void on(BeneficiaireUpdatedEvent event) {
        this.nom = event.nom();
        this.prenom = event.prenom();
        this.rib = event.rib();
        this.type = event.type();
    }

    private static void verifierRegles(String nom, String rib, TypePersonne type) {
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("Le nom du beneficiaire est obligatoire");
        if (type == null)
            throw new IllegalArgumentException("Le type de personne est obligatoire");
        if (!validerRib(rib))
            throw new IllegalArgumentException("RIB invalide : " + rib);
    }

    /**
     * Simule l'appel au service REST de validation du RIB (POC).
     * Regle : un RIB marocain contient exactement 24 chiffres.
     */
    private static boolean validerRib(String rib) {
        return rib != null && rib.matches("\\d{24}");
    }
}
