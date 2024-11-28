package be.kdg.enviroalert.adapter;

import be.kdg.enviroalert.designpattern.strategypattern.DataEvent;
import org.springframework.stereotype.Component;

@Component
public class EventAdapter {
    public DataEvent adapt(RawEvent rawEvent) {
        return new DataEvent(rawEvent.getType(), rawEvent.getNumericData());
    }
}
