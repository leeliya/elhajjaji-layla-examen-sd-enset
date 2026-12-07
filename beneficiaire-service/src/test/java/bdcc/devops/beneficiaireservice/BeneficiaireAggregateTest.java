package bdcc.devops.beneficiaireservice;

import bdcc.devops.beneficiaireservice.commands.aggregates.BeneficiaireAggregate;
import bdcc.devops.coreapi.beneficiaire.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BeneficiaireAggregateTest {

    private static final String ID = "b1";
    private static final String RIB_OK = "123456789012345678901234"; // 24 chiffres

    private FixtureConfiguration<BeneficiaireAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaireAggregate.class);
    }

    @Test
    void creationAvecRibValide_emetBeneficiaireCreatedEvent() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand(ID, "Alami", "Sara", RIB_OK, TypePersonne.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaireCreatedEvent(ID, "Alami", "Sara", RIB_OK, TypePersonne.PHYSIQUE));
    }

    @Test
    void creationAvecRibInvalide_estRejetee() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand(ID, "Alami", "Sara", "123ABC", TypePersonne.PHYSIQUE))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void creationSansNom_estRejetee() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand(ID, "", "Sara", RIB_OK, TypePersonne.PHYSIQUE))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void miseAJour_emetBeneficiaireUpdatedEvent() {
        String nouveauRib = "999999999999999999999999";
        fixture.given(new BeneficiaireCreatedEvent(ID, "Alami", "Sara", RIB_OK, TypePersonne.PHYSIQUE))
                .when(new UpdateBeneficiaireCommand(ID, "Alami SARL", null, nouveauRib, TypePersonne.MORALE))
                .expectEvents(new BeneficiaireUpdatedEvent(ID, "Alami SARL", null, nouveauRib, TypePersonne.MORALE));
    }
}
