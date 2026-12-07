package ma.enset.transferservice.commonapi.events;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class TransferExecutedEvent extends BaseEvent<String> {
    public TransferExecutedEvent(String id) {
        super(id);
    }
}
