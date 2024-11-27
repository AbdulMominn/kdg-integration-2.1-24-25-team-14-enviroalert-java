package be.kdg.enviroalert.domain.designpattern.compositepattern;

import be.kdg.enviroalert.domain.designpattern.strategypattern.DataEvent;
import be.kdg.enviroalert.domain.designpattern.strategypattern.DataProcessor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


public class CompositeProcessor implements DataProcessor {
    private final List<DataProcessor> processors = new ArrayList<>();

    public void addProcessor(DataProcessor processor) {
        processors.add(processor);
    }

    @Override
    public void process(DataEvent event) {
        processors.forEach(processor -> processor.process(event));
    }
}
