package be.kdg.enviroalert.service.Graphs;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatisticsDataService {
    Map<String, Object> analyzeAndPrepareData(String macAddress);

    Map<String, Double> calculateWeeklyAverages(String macAddress, LocalDate startDate, LocalDate endDate);

    Map<String, List<Map<String, Object>>> groupDataForToday(String macAddress);

    Map<String, List<Map<String, Object>>> groupDataForCurrentWeek(String macAddress);

    Map<String, List<Map<String, Object>>> groupDataForPreviousWeek(String macAddress);

    Map<String, List<Map<String, Object>>> groupDataForPeriod(String macAddress, LocalDate startDate, LocalDate endDate);

    Map<String, Double> groupDataForPreviousMonth(String macAddress, LocalDate month);
}
