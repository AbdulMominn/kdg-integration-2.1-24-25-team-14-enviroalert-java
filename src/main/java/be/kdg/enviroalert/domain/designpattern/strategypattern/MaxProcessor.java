package be.kdg.enviroalert.domain.designpattern.strategypattern;

public class MaxProcessor implements DataProcessor {
    @Override
    public void process(DataEvent event) {
        double maximum = event.getData().stream().mapToInt(Integer::intValue).max().orElse(0);
        System.out.println("Maximum: " + maximum);
    }
}
