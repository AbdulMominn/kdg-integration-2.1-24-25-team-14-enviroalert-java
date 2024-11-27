package be.kdg.enviroalert.domain.designpattern.strategypattern;

import java.util.List;

public class DataEvent {
    private String eventType;
    private List<Integer> data;

    public DataEvent(String eventType, List<Integer> data) {
        this.eventType = eventType;
        this.data = data;
    }

    public List<Integer> getData() {
        return data;
    }

    public String getEventType() {
        return eventType;
    }
}
