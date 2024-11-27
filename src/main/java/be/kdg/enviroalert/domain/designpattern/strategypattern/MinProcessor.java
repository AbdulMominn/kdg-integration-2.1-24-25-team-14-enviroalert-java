package be.kdg.enviroalert.domain.designpattern.strategypattern;

public class MinProcessor implements DataProcessor {
    @Override
    public void process(DataEvent event) {
        double minimum = event.getData().stream().mapToInt(Integer::intValue).min().orElse(0);
        System.out.println("Minimum: " + minimum);
    }
}
