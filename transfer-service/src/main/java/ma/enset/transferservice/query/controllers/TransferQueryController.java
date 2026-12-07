package ma.enset.transferservice.query.controllers;

import lombok.AllArgsConstructor;
import ma.enset.transferservice.commonapi.queries.GetAllTransfersQuery;
import ma.enset.transferservice.commonapi.queries.GetTransferByIdQuery;
import ma.enset.transferservice.commonapi.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.entities.Transfer;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/transfers")
@AllArgsConstructor
public class TransferQueryController {
    private QueryGateway queryGateway;

    @GetMapping("/all")
    public CompletableFuture<List<Transfer>> getAll() {
        return queryGateway.query(new GetAllTransfersQuery(),
                ResponseTypes.multipleInstancesOf(Transfer.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Transfer> getById(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(Transfer.class));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<List<Transfer>> getByBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Transfer.class));
    }
}
