package bdcc.devops.virementservice.commands.aggregates;

import bdcc.devops.coreapi.virement.*;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor // requis par Axon pour reconstruire l'agregat a partir des evenements
public class VirementAggregate {

    private static final double MONTANT_MINIMUM = 100;

    @AggregateIdentifier
    private String id;
    private double montant;
    private StatutVirement statut;

    // ---------- Creation ----------

    @CommandHandler
    public VirementAggregate(CreateVirementCommand cmd) {
        if (cmd.beneficiaireId() == null || cmd.beneficiaireId().isBlank())
            throw new IllegalArgumentException("Le beneficiaire est obligatoire");
        if (cmd.montant() <= MONTANT_MINIMUM)
            throw new IllegalArgumentException("Le montant doit etre strictement superieur a 100 DH");
        if (!verifierSolde(cmd.ribSource(), cmd.montant()))
            throw new IllegalArgumentException("Solde insuffisant sur le compte " + cmd.ribSource());

        AggregateLifecycle.apply(new VirementCreatedEvent(
                cmd.id(), cmd.beneficiaireId(), cmd.ribSource(), cmd.montant(),
                cmd.description(), cmd.date(), cmd.type(), StatutVirement.PENDING));
    }

    @EventSourcingHandler
    public void on(VirementCreatedEvent event) {
        this.id = event.id();
        this.montant = event.montant();
        this.statut = event.statut();
    }

    // ---------- Changements d'etat ----------

    @CommandHandler
    public void handle(ExecuteVirementCommand cmd) {
        changerStatut(StatutVirement.EXECUTED, null);
    }

    @CommandHandler
    public void handle(RejectVirementCommand cmd) {
        changerStatut(StatutVirement.REJECTED, cmd.motif());
    }

    @CommandHandler
    public void handle(CancelVirementCommand cmd) {
        changerStatut(StatutVirement.CANCELED, null);
    }

    @EventSourcingHandler
    public void on(VirementStatutChangedEvent event) {
        this.statut = event.nouveauStatut();
    }

    private void changerStatut(StatutVirement cible, String motif) {
        if (!statut.peutPasserA(cible))
            throw new IllegalStateException("Transition interdite : " + statut + " -> " + cible);
        AggregateLifecycle.apply(new VirementStatutChangedEvent(id, statut, cible, motif));
    }

    /**
     * Simule l'appel au service de consultation du solde (POC).
     * Solde fictif de 10 000 DH pour tous les comptes.
     */
    private static boolean verifierSolde(String ribSource, double montant) {
        double soldeSimule = 10_000;
        return montant <= soldeSimule;
    }
}
