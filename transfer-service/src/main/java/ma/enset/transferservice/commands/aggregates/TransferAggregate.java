package ma.enset.transferservice.commands.aggregates;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import ma.enset.transferservice.commonapi.commands.CancelTransferCommand;
import ma.enset.transferservice.commonapi.commands.CreateTransferCommand;
import ma.enset.transferservice.commonapi.commands.ExecuteTransferCommand;
import ma.enset.transferservice.commonapi.commands.RejectTransferCommand;
import ma.enset.transferservice.commonapi.enums.TransferStatus;
import ma.enset.transferservice.commonapi.enums.TransferType;
import ma.enset.transferservice.commonapi.events.TransferCanceledEvent;
import ma.enset.transferservice.commonapi.events.TransferCreatedEvent;
import ma.enset.transferservice.commonapi.events.TransferExecutedEvent;
import ma.enset.transferservice.commonapi.events.TransferRejectedEvent;
import ma.enset.transferservice.commonapi.exceptions.InsufficientBalanceException;
import ma.enset.transferservice.commonapi.exceptions.InvalidAmountException;
import ma.enset.transferservice.commonapi.exceptions.InvalidStatusTransitionException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDateTime;

@Aggregate
@Getter
@Slf4j
public class TransferAggregate {
    private static final double MONTANT_MINIMUM = 100;
    private static final double SOLDE_SIMULE = 10000;

    @AggregateIdentifier
    private String transferId;
    private String beneficiaryId;
    private String ribSource;
    private double montant;
    private String description;
    private LocalDateTime date;
    private TransferType type;
    private TransferStatus status;

    // Requis par Axon
    public TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        log.info("CreateTransferCommand received");
        if (command.getMontant() <= MONTANT_MINIMUM)
            throw new InvalidAmountException("Montant invalide : " + command.getMontant()
                    + " DH (le montant doit etre superieur a " + MONTANT_MINIMUM + " DH)");
        if (!checkBalanceRemote(command.getRibSource(), command.getMontant()))
            throw new InsufficientBalanceException("Solde insuffisant pour le compte " + command.getRibSource()
                    + " : montant demande " + command.getMontant() + " DH");
        AggregateLifecycle.apply(new TransferCreatedEvent(
                command.getId(),
                command.getBeneficiaryId(),
                command.getRibSource(),
                command.getMontant(),
                command.getDescription(),
                LocalDateTime.now(),
                command.getType(),
                TransferStatus.PENDING
        ));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        log.info("TransferCreatedEvent occurred");
        this.transferId = event.getId();
        this.beneficiaryId = event.getBeneficiaryId();
        this.ribSource = event.getRibSource();
        this.montant = event.getMontant();
        this.description = event.getDescription();
        this.date = event.getDate();
        this.type = event.getType();
        this.status = event.getStatus();
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        log.info("ExecuteTransferCommand received");
        checkTransition(TransferStatus.EXECUTED);
        AggregateLifecycle.apply(new TransferExecutedEvent(command.getId()));
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent event) {
        log.info("TransferExecutedEvent occurred");
        this.status = TransferStatus.EXECUTED;
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        log.info("RejectTransferCommand received");
        checkTransition(TransferStatus.REJECTED);
        AggregateLifecycle.apply(new TransferRejectedEvent(command.getId(), command.getRaison()));
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent event) {
        log.info("TransferRejectedEvent occurred");
        this.status = TransferStatus.REJECTED;
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        log.info("CancelTransferCommand received");
        checkTransition(TransferStatus.CANCELED);
        AggregateLifecycle.apply(new TransferCanceledEvent(command.getId()));
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent event) {
        log.info("TransferCanceledEvent occurred");
        this.status = TransferStatus.CANCELED;
    }

    /**
     * Transitions autorisees : PENDING -> EXECUTED | REJECTED | CANCELED.
     * EXECUTED, REJECTED et CANCELED sont des etats finaux.
     */
    private void checkTransition(TransferStatus cible) {
        boolean autorisee = this.status == TransferStatus.PENDING
                && (cible == TransferStatus.EXECUTED
                || cible == TransferStatus.REJECTED
                || cible == TransferStatus.CANCELED);
        if (!autorisee)
            throw new InvalidStatusTransitionException("Transition interdite : " + this.status + " -> " + cible);
    }

    /**
     * Simule l'appel au service distant de gestion des comptes.
     * Solde simule = 10000 DH : le solde est insuffisant si montant > 10000.
     */
    private boolean checkBalanceRemote(String rib, double montant) {
        log.info("Appel (simule) du service des comptes pour le RIB {}", rib);
        return montant <= SOLDE_SIMULE;
    }
}
