package ma.enset.transferservice.commonapi.events;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class TransferCanceledEvent extends BaseEvent<String> {
    public TransferCanceledEvent(String id) {
        super(id);
    }
}
