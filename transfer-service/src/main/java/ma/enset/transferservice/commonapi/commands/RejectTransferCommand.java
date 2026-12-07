package ma.enset.transferservice.commonapi.commands;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class RejectTransferCommand extends BaseCommand<String> {
    private String raison;

    public RejectTransferCommand(String id, String raison) {
        super(id);
        this.raison = raison;
    }
}
