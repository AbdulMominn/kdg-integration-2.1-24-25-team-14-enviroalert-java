package be.kdg.enviroalert.service.Graphs;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatisticsDataService {

    Map<String, List<Map<String, Object>>> groupDataForPeriod(String macAddress, LocalDate startDate, LocalDate endDate);

    List<Map<String, Object>> groupDataForToday(String macAddress);

    List<Map<String, Object>> calculateWeeklyAverages(String macAddress);

    List<Map<String, Object>> calculateDailyAverages(String macAddress);

    List<Map<String, Object>> prepareRadarChartData(String macAddress);

    List<Map<String, Object>> preparePolarChartData(String macAddress);


}