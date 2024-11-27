package be.kdg.enviroalert.domain.designpattern.adapterpattern;

import be.kdg.enviroalert.domain.designpattern.strategypattern.DataEvent;
import org.springframework.stereotype.Component;

@Component
public class EventAdapter {
    public DataEvent adapt(RawEvent rawEvent) {
        return new DataEvent(rawEvent.getType(), rawEvent.getNumericData());
    }
}
