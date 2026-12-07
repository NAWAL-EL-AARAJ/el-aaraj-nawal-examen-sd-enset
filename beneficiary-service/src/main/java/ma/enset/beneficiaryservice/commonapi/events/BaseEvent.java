package ma.enset.beneficiaryservice.commonapi.events;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public abstract class BaseEvent<T> {
    private T id;

    public BaseEvent(T id) {
        this.id = id;
    }
}
