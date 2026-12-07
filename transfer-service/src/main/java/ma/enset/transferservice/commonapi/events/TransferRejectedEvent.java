package ma.enset.transferservice.commonapi.events;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class TransferRejectedEvent extends BaseEvent<String> {
    private String raison;

    public TransferRejectedEvent(String id, String raison) {
        super(id);
        this.raison = raison;
    }
}
