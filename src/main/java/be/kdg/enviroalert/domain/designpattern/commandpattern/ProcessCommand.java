package be.kdg.enviroalert.domain.designpattern.commandpattern;

import be.kdg.enviroalert.domain.designpattern.strategypattern.DataEvent;
import be.kdg.enviroalert.domain.designpattern.strategypattern.DataProcessor;
import org.springframework.stereotype.Component;

public class ProcessCommand {
    private final DataProcessor processor;
    private final DataEvent event;

    public ProcessCommand(DataProcessor processor, DataEvent event) {
        this.processor = processor;
        this.event = event;
    }

    public void execute() {
        processor.process(event);
    }
}
