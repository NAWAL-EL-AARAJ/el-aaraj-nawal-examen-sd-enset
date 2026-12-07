package ma.enset.transferservice.commonapi.commands;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class CancelTransferCommand extends BaseCommand<String> {
    public CancelTransferCommand(String id) {
        super(id);
    }
}
