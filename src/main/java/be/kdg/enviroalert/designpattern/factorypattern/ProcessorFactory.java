package be.kdg.enviroalert.designpattern.factorypattern;

import be.kdg.enviroalert.designpattern.strategypattern.*;
import be.kdg.enviroalert.domain.designpattern.strategypattern.*;
import org.springframework.stereotype.Component;

@Component
public class ProcessorFactory {
    public static DataProcessor createProcessor(String eventType) {
        return switch (eventType) {
            case "SUM" -> new SumProcessor();
            case "AVERAGE" -> new AverageProcessor();
            case "MAX" -> new MaxProcessor();
            case "MIN" -> new MinProcessor();
            default -> throw new IllegalArgumentException("Unsupported event type");
        };
    }
}
