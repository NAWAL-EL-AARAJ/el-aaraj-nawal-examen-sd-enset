package ma.enset.transferservice.commands.controllers;

import lombok.AllArgsConstructor;
import ma.enset.transferservice.commonapi.commands.CancelTransferCommand;
import ma.enset.transferservice.commonapi.commands.CreateTransferCommand;
import ma.enset.transferservice.commonapi.commands.ExecuteTransferCommand;
import ma.enset.transferservice.commonapi.commands.RejectTransferCommand;
import ma.enset.transferservice.commonapi.dtos.CreateTransferRequestDTO;
import ma.enset.transferservice.commonapi.dtos.RejectTransferRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/transfers")
@AllArgsConstructor
public class TransferCommandController {
    private CommandGateway commandGateway;
    private EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<String> createTransfer(@RequestBody CreateTransferRequestDTO request) {
        return commandGateway.send(new CreateTransferCommand(
                UUID.randomUUID().toString(),
                request.getBeneficiaryId(),
                request.getRibSource(),
                request.getMontant(),
                request.getDescription(),
                request.getType()
        ));
    }

    @PutMapping("/{id}/execute")
    public CompletableFuture<String> executeTransfer(@PathVariable String id) {
        return commandGateway.send(new ExecuteTransferCommand(id));
    }

    @PutMapping("/{id}/reject")
    public CompletableFuture<String> rejectTransfer(@PathVariable String id,
                                                    @RequestBody(required = false) RejectTransferRequestDTO request) {
        String raison = request != null ? request.getRaison() : null;
        return commandGateway.send(new RejectTransferCommand(id, raison));
    }

    @PutMapping("/{id}/cancel")
    public CompletableFuture<String> cancelTransfer(@PathVariable String id) {
        return commandGateway.send(new CancelTransferCommand(id));
    }

    @GetMapping("/eventStore/{id}")
    public Stream eventStore(@PathVariable String id) {
        return eventStore.readEvents(id).asStream();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> exceptionHandler(Exception exception) {
        Throwable cause = exception;
        while (cause.getCause() != null && cause.getCause() != cause) cause = cause.getCause();
        return new ResponseEntity<>(cause.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
