package be.kdg.enviroalert.service.Graphs;

import be.kdg.enviroalert.service.SensorDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
public class StatisticsDataSmokeLevel implements StatisticsDataService {

    private final SensorDataService sensorDataService;
    private static final Logger logger = LoggerFactory.getLogger(StatisticsDataSmokeLevel.class);

    public StatisticsDataSmokeLevel(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }

    @Override
    public Map<String, Object> analyzeAndPrepareData(String macAddress) {
        return Map.of();
    }

    @Override
    public Map<String, List<Map<String, Object>>> groupDataForPeriod(String macAddress, LocalDate startDate, LocalDate endDate) {
        return Map.of();
    }

    @Override
    public Map<String, List<Map<String, Object>>> groupDataForToday(String macAddress) {
        return Map.of();
    }

    @Override
    public Map<String, List<Map<String, Object>>> groupDataForCurrentWeek(String macAddress) {
        return Map.of();
    }

    @Override
    public Map<String, List<Map<String, Object>>> groupDataForPreviousWeek(String macAddress) {
        return Map.of();
    }

    @Override
    public Map<String, Double> calculateWeeklyAverages(String macAddress) {
        return Map.of();
    }


}
