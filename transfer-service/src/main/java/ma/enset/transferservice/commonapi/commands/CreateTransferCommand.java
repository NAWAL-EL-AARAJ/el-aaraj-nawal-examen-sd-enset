package ma.enset.transferservice.commonapi.commands;

import ma.enset.transferservice.commonapi.enums.TransferType;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CreateTransferCommand extends BaseCommand<String> {
    private String beneficiaryId;
    private String ribSource;
    private double montant;
    private String description;
    private TransferType type;

    public CreateTransferCommand(String id, String beneficiaryId, String ribSource, double montant, String description, TransferType type) {
        super(id);
        this.beneficiaryId = beneficiaryId;
        this.ribSource = ribSource;
        this.montant = montant;
        this.description = description;
        this.type = type;
    }
}
