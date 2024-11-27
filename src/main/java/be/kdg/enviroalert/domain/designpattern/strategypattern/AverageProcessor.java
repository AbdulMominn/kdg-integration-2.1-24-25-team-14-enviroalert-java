package be.kdg.enviroalert.domain.designpattern.strategypattern;

public class AverageProcessor implements DataProcessor {
    @Override
    public void process(DataEvent event) {
        double average = event.getData().stream().mapToInt(Integer::intValue).average().orElse(0);
        System.out.println("Average: " + average);
    }
}
