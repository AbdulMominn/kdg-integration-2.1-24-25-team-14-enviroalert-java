package be.kdg.enviroalert.designpattern.commandpattern;

import be.kdg.enviroalert.designpattern.strategypattern.DataEvent;
import be.kdg.enviroalert.designpattern.strategypattern.DataProcessor;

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
