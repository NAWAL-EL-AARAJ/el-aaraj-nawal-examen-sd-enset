package ma.enset.beneficiaryservice.commands.controllers;

import ma.enset.beneficiaryservice.commonapi.commands.CreateBeneficiaryCommand;
import ma.enset.beneficiaryservice.commonapi.commands.UpdateBeneficiaryCommand;
import ma.enset.beneficiaryservice.commonapi.dtos.CreateBeneficiaryRequestDTO;
import ma.enset.beneficiaryservice.commonapi.dtos.UpdateBeneficiaryRequestDTO;
import lombok.AllArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

@RestController
@RequestMapping("/commands/beneficiaries")
@AllArgsConstructor
public class BeneficiaryCommandController {
    private CommandGateway commandGateway;
    private EventStore eventStore;

    @PostMapping("/create")
    public CompletableFuture<String> createBeneficiary(@RequestBody CreateBeneficiaryRequestDTO request) {
        return commandGateway.send(new CreateBeneficiaryCommand(
                UUID.randomUUID().toString(),
                request.getNom(),
                request.getPrenom(),
                request.getRib(),
                request.getType()
        ));
    }

    @PutMapping("/update/{id}")
    public CompletableFuture<String> updateBeneficiary(@PathVariable String id,
                                                      @RequestBody UpdateBeneficiaryRequestDTO request) {
        return commandGateway.send(new UpdateBeneficiaryCommand(
                id,
                request.getNom(),
                request.getPrenom(),
                request.getRib(),
                request.getType()
        ));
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
