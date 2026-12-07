package bdcc.devops.virementservice;

import bdcc.devops.coreapi.virement.*;
import bdcc.devops.virementservice.commands.aggregates.VirementAggregate;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static bdcc.devops.coreapi.virement.StatutVirement.*;

class VirementAggregateTest {

    private static final String ID = "v1";
    private static final String BEN = "b1";
    private static final String RIB = "123456789012345678901234";
    private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 7, 10, 0);

    private FixtureConfiguration<VirementAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(VirementAggregate.class);
    }

    private CreateVirementCommand creer(double montant) {
        return new CreateVirementCommand(ID, BEN, RIB, montant, "Loyer", DATE, TypeVirement.NORMAL);
    }

    private VirementCreatedEvent cree() {
        return new VirementCreatedEvent(ID, BEN, RIB, 500, "Loyer", DATE, TypeVirement.NORMAL, PENDING);
    }

    // ---------- Regles de creation ----------

    @Test
    void creationValide_virementPending() {
        fixture.givenNoPriorActivity().when(creer(500)).expectEvents(cree());
    }

    @Test
    void montantEgalA100_rejete() {
        fixture.givenNoPriorActivity().when(creer(100))
                .expectException(IllegalArgumentException.class).expectNoEvents();
    }

    @Test
    void soldeInsuffisant_rejete() {
        fixture.givenNoPriorActivity().when(creer(20_000))
                .expectException(IllegalArgumentException.class).expectNoEvents();
    }

    // ---------- Transitions autorisees ----------

    @Test
    void pendingVersExecuted() {
        fixture.given(cree()).when(new ExecuteVirementCommand(ID))
                .expectEvents(new VirementStatutChangedEvent(ID, PENDING, EXECUTED, null));
    }

    @Test
    void pendingVersRejected() {
        fixture.given(cree()).when(new RejectVirementCommand(ID, "Fraude suspectee"))
                .expectEvents(new VirementStatutChangedEvent(ID, PENDING, REJECTED, "Fraude suspectee"));
    }

    @Test
    void pendingVersCanceled() {
        fixture.given(cree()).when(new CancelVirementCommand(ID))
                .expectEvents(new VirementStatutChangedEvent(ID, PENDING, CANCELED, null));
    }

    // ---------- Transitions interdites ----------

    @Test
    void executedVersCanceled_interdit() {
        fixture.given(cree(), new VirementStatutChangedEvent(ID, PENDING, EXECUTED, null))
                .when(new CancelVirementCommand(ID))
                .expectException(IllegalStateException.class).expectNoEvents();
    }

    @Test
    void rejectedVersExecuted_interdit() {
        fixture.given(cree(), new VirementStatutChangedEvent(ID, PENDING, REJECTED, "x"))
                .when(new ExecuteVirementCommand(ID))
                .expectException(IllegalStateException.class).expectNoEvents();
    }

    @Test
    void canceledVersExecuted_interdit() {
        fixture.given(cree(), new VirementStatutChangedEvent(ID, PENDING, CANCELED, null))
                .when(new ExecuteVirementCommand(ID))
                .expectException(IllegalStateException.class).expectNoEvents();
    }
}
