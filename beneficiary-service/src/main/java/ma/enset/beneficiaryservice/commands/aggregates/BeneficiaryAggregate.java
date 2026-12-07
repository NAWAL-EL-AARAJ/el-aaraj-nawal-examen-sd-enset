package ma.enset.beneficiaryservice.commands.aggregates;

import ma.enset.beneficiaryservice.commonapi.commands.CreateBeneficiaryCommand;
import ma.enset.beneficiaryservice.commonapi.commands.UpdateBeneficiaryCommand;
import ma.enset.beneficiaryservice.commonapi.enums.TypePersonne;
import ma.enset.beneficiaryservice.commonapi.events.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.commonapi.events.BeneficiaryUpdatedEvent;
import ma.enset.beneficiaryservice.commonapi.exceptions.InvalidRibException;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@Slf4j
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private String beneficiaryId;
    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne type;

    // Requis par Axon
    public BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        log.info("CreateBeneficiaryCommand received");
        checkBusinessRules(command.getNom(), command.getPrenom(), command.getRib());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.getId(),
                command.getNom(),
                command.getPrenom(),
                command.getRib(),
                command.getType()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        log.info("BeneficiaryCreatedEvent occurred");
        this.beneficiaryId = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        log.info("UpdateBeneficiaryCommand received");
        checkBusinessRules(command.getNom(), command.getPrenom(), command.getRib());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(
                command.getId(),
                command.getNom(),
                command.getPrenom(),
                command.getRib(),
                command.getType()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryUpdatedEvent event) {
        log.info("BeneficiaryUpdatedEvent occurred");
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    private void checkBusinessRules(String nom, String prenom, String rib) {
        if (nom == null || nom.isBlank())
            throw new IllegalArgumentException("Le nom ne doit pas etre vide");
        if (prenom == null || prenom.isBlank())
            throw new IllegalArgumentException("Le prenom ne doit pas etre vide");
        if (!validateRibRemote(rib))
            throw new InvalidRibException("RIB invalide : " + rib + " (le RIB doit contenir exactement 24 chiffres)");
    }

    /**
     * Simule l'appel d'un service REST distant de validation de RIB.
     * Un RIB est considere valide s'il contient exactement 24 chiffres.
     */
    private boolean validateRibRemote(String rib) {
        log.info("Appel (simule) du service distant de validation du RIB {}", rib);
        return rib != null && rib.matches("\\d{24}");
    }
}
