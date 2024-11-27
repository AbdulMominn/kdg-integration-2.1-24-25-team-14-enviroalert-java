package be.kdg.enviroalert.domain.designpattern;

import be.kdg.enviroalert.domain.designpattern.adapterpattern.EventAdapter;
import be.kdg.enviroalert.domain.designpattern.adapterpattern.RawEvent;
import be.kdg.enviroalert.domain.designpattern.commandpattern.ProcessCommand;
import be.kdg.enviroalert.domain.designpattern.factorypattern.ProcessorFactory;
import be.kdg.enviroalert.domain.designpattern.strategypattern.DataEvent;
import be.kdg.enviroalert.domain.designpattern.strategypattern.DataProcessor;

import java.util.Arrays;


public class TestClass {
    public static void main(String[] args) {
        RawEvent rawEvent = new RawEvent("SUM", Arrays.asList(1, 2, 3, 4, 5));

        EventAdapter adapter = new EventAdapter();
        DataEvent dataEvent = adapter.adapt(rawEvent);

        DataProcessor processor = ProcessorFactory.createProcessor(dataEvent.getEventType());

        ProcessCommand command = new ProcessCommand(processor, dataEvent);
        command.execute();
    }
}
