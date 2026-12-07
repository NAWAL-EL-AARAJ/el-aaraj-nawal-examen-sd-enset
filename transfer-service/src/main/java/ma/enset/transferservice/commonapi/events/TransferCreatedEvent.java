package ma.enset.transferservice.commonapi.events;

import ma.enset.transferservice.commonapi.enums.TransferStatus;
import ma.enset.transferservice.commonapi.enums.TransferType;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class TransferCreatedEvent extends BaseEvent<String> {
    private String beneficiaryId;
    private String ribSource;
    private double montant;
    private String description;
    private LocalDateTime date;
    private TransferType type;
    private TransferStatus status;

    public TransferCreatedEvent(String id, String beneficiaryId, String ribSource, double montant, String description, LocalDateTime date, TransferType type, TransferStatus status) {
        super(id);
        this.beneficiaryId = beneficiaryId;
        this.ribSource = ribSource;
        this.montant = montant;
        this.description = description;
        this.date = date;
        this.type = type;
        this.status = status;
    }
}
