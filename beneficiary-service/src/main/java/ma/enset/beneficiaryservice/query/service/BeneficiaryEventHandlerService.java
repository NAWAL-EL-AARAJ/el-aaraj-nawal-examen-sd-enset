package ma.enset.beneficiaryservice.query.service;

import ma.enset.beneficiaryservice.commonapi.events.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.commonapi.events.BeneficiaryUpdatedEvent;
import ma.enset.beneficiaryservice.commonapi.queries.GetAllBeneficiariesQuery;
import ma.enset.beneficiaryservice.commonapi.queries.GetBeneficiaryByIdQuery;
import ma.enset.beneficiaryservice.query.entities.Beneficiary;
import ma.enset.beneficiaryservice.query.repositories.BeneficiaryRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class BeneficiaryEventHandlerService {
    private BeneficiaryRepository beneficiaryRepository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        log.info("Query side : BeneficiaryCreatedEvent received");
        Beneficiary beneficiary = new Beneficiary(
                event.getId(), event.getNom(), event.getPrenom(), event.getRib(), event.getType());
        beneficiaryRepository.save(beneficiary);
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        log.info("Query side : BeneficiaryUpdatedEvent received");
        Beneficiary beneficiary = beneficiaryRepository.findById(event.getId())
                .orElse(new Beneficiary());
        beneficiary.setId(event.getId());
        beneficiary.setNom(event.getNom());
        beneficiary.setPrenom(event.getPrenom());
        beneficiary.setRib(event.getRib());
        beneficiary.setType(event.getType());
        beneficiaryRepository.save(beneficiary);
    }

    @QueryHandler
    public List<Beneficiary> on(GetAllBeneficiariesQuery query) {
        return beneficiaryRepository.findAll();
    }

    @QueryHandler
    public Beneficiary on(GetBeneficiaryByIdQuery query) {
        return beneficiaryRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Beneficiaire introuvable : " + query.getId()));
    }
}
