package ma.enset.transferservice.commands.aggregates;

import ma.enset.transferservice.commonapi.commands.CancelTransferCommand;
import ma.enset.transferservice.commonapi.commands.CreateTransferCommand;
import ma.enset.transferservice.commonapi.commands.ExecuteTransferCommand;
import ma.enset.transferservice.commonapi.enums.TransferStatus;
import ma.enset.transferservice.commonapi.enums.TransferType;
import ma.enset.transferservice.commonapi.events.TransferCreatedEvent;
import ma.enset.transferservice.commonapi.events.TransferExecutedEvent;
import ma.enset.transferservice.commonapi.exceptions.InvalidAmountException;
import ma.enset.transferservice.commonapi.exceptions.InvalidStatusTransitionException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.axonframework.test.matchers.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferAggregateTest {
    private static final String ID = "T-1";
    private static final String BENEFICIARY_ID = "B-1";
    private static final String RIB = "123456789012345678901234";

    private FixtureConfiguration<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    private TransferCreatedEvent createdEvent() {
        return new TransferCreatedEvent(ID, BENEFICIARY_ID, RIB, 500, "Loyer",
                LocalDateTime.now(), TransferType.NORMAL, TransferStatus.PENDING);
    }

    @Test
    void creationValide() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(ID, BENEFICIARY_ID, RIB, 500, "Loyer", TransferType.NORMAL))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(payloadsMatching(exactSequenceOf(
                        org.hamcrest.Matchers.instanceOf(TransferCreatedEvent.class),
                        andNoMore())))
                .expectState(aggregate -> {
                    assertEquals(ID, aggregate.getTransferId());
                    assertEquals(500, aggregate.getMontant());
                    assertEquals(TransferStatus.PENDING, aggregate.getStatus());
                });
    }

    @Test
    void montantInvalide() {
        fixture.givenNoPriorActivity()
                .when(new CreateTransferCommand(ID, BENEFICIARY_ID, RIB, 100, "Trop petit", TransferType.NORMAL))
                .expectException(InvalidAmountException.class)
                .expectNoEvents();
    }

    @Test
    void transitionPendingVersExecutedAutorisee() {
        fixture.given(createdEvent())
                .when(new ExecuteTransferCommand(ID))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new TransferExecutedEvent(ID))
                .expectState(aggregate -> assertEquals(TransferStatus.EXECUTED, aggregate.getStatus()));
    }

    @Test
    void transitionExecutedVersCanceledRefusee() {
        fixture.given(createdEvent(), new TransferExecutedEvent(ID))
                .when(new CancelTransferCommand(ID))
                .expectException(InvalidStatusTransitionException.class)
                .expectNoEvents();
    }
}
