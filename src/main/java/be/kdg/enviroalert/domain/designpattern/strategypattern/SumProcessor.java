package be.kdg.enviroalert.domain.designpattern.strategypattern;

public class SumProcessor implements DataProcessor {
    @Override
    public void process(DataEvent event) {
        int sum = event.getData().stream().mapToInt(Integer::intValue).sum();
        System.out.println("Sum: " + sum);
    }
}
