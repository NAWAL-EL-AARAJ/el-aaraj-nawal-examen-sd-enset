package ma.enset.transferservice.query.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.transferservice.commonapi.enums.TransferStatus;
import ma.enset.transferservice.commonapi.events.TransferCanceledEvent;
import ma.enset.transferservice.commonapi.events.TransferCreatedEvent;
import ma.enset.transferservice.commonapi.events.TransferExecutedEvent;
import ma.enset.transferservice.commonapi.events.TransferRejectedEvent;
import ma.enset.transferservice.commonapi.queries.GetAllTransfersQuery;
import ma.enset.transferservice.commonapi.queries.GetTransferByIdQuery;
import ma.enset.transferservice.commonapi.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.entities.Transfer;
import ma.enset.transferservice.query.repositories.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class TransferEventHandlerService {
    private TransferRepository transferRepository;

    @EventHandler
    public void on(TransferCreatedEvent event) {
        log.info("Query side : TransferCreatedEvent received");
        Transfer transfer = new Transfer(
                event.getId(),
                event.getBeneficiaryId(),
                event.getRibSource(),
                event.getMontant(),
                event.getDescription(),
                event.getDate(),
                event.getType(),
                event.getStatus(),
                null);
        transferRepository.save(transfer);
    }

    @EventHandler
    public void on(TransferExecutedEvent event) {
        log.info("Query side : TransferExecutedEvent received");
        updateStatus(event.getId(), TransferStatus.EXECUTED, null);
    }

    @EventHandler
    public void on(TransferRejectedEvent event) {
        log.info("Query side : TransferRejectedEvent received");
        updateStatus(event.getId(), TransferStatus.REJECTED, event.getRaison());
    }

    @EventHandler
    public void on(TransferCanceledEvent event) {
        log.info("Query side : TransferCanceledEvent received");
        updateStatus(event.getId(), TransferStatus.CANCELED, null);
    }

    private void updateStatus(String id, TransferStatus status, String raison) {
        Transfer transfer = transferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Virement introuvable : " + id));
        transfer.setStatus(status);
        if (raison != null) transfer.setRaisonRejet(raison);
        transferRepository.save(transfer);
    }

    @QueryHandler
    public List<Transfer> on(GetAllTransfersQuery query) {
        return transferRepository.findAll();
    }

    @QueryHandler
    public Transfer on(GetTransferByIdQuery query) {
        return transferRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Virement introuvable : " + query.getId()));
    }

    @QueryHandler
    public List<Transfer> on(GetTransfersByBeneficiaryQuery query) {
        return transferRepository.findByBeneficiaryId(query.getBeneficiaryId());
    }
}
