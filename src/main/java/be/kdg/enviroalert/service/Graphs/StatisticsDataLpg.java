package be.kdg.enviroalert.service.Graphs;

import be.kdg.enviroalert.domain.LpgLevelInfo;
import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.service.SensorDataService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsDataLpg implements StatisticsDataService {

    private final SensorDataService sensorDataService;

    public StatisticsDataLpg(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }

    @Override
    public Map<String, Object> analyzeAndPrepareData(String macAddress) {
        Map<String, List<Map<String, Object>>> todayLpgData = groupDataForToday(macAddress);
        Map<String, Double> currentWeekLpgData = calculateWeeklyAverages(macAddress, LocalDate.now().with(DayOfWeek.MONDAY), LocalDate.now().with(DayOfWeek.SUNDAY));
        Map<String, Double> previousWeekLpgData = calculateWeeklyAverages(macAddress, LocalDate.now().with(DayOfWeek.MONDAY).minusWeeks(1), LocalDate.now().with(DayOfWeek.SUNDAY).minusWeeks(1));
        Map<String, Double> previousMonthLpgData = groupDataForPreviousMonth(macAddress, LocalDate.now().minusMonths(1));

        Map<String, Object> result = new HashMap<>();
        result.put("todayLpgData", todayLpgData);
        result.put("currentWeekLpgData", currentWeekLpgData);
        result.put("previousWeekLpgData", previousWeekLpgData);
        result.put("previousMonthLpgData", previousMonthLpgData);

        return result;
    }

    @Override
    public Map<String, Double> calculateWeeklyAverages(String macAddress, LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, List<Double>> weeklyLpgLevel = new HashMap<>();

        for (SensorData sensorData : sensorDataService.getSensorDataByMacAddress(macAddress)) {
            if (sensorData instanceof LpgLevelInfo lpgLevelInfo) {
                LocalDate date = lpgLevelInfo.getRegisteredTime().toLocalDate();
                if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                    weeklyLpgLevel.computeIfAbsent(date, k -> new ArrayList<>()).add(lpgLevelInfo.getLpgLevel());
                }
            }
        }

        return weeklyLpgLevel.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toString(),
                        entry -> entry.getValue().stream()
                                .mapToDouble(Double::doubleValue)
                                .average()
                                .orElse(0.0)
                ));
    }

    @Override
    public Map<String, List<Map<String, Object>>> groupDataForToday(String macAddress) {
        LocalDate today = LocalDate.now();
        return groupDataForPeriod(macAddress, today, today);
    }

    @Override
    public Map<String, List<Map<String, Object>>> groupDataForCurrentWeek(String macAddress) {
        LocalDate startOfWeek = LocalDate.now().with(DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);
        return groupDataForPeriod(macAddress, startOfWeek, endOfWeek);
    }

    @Override
    public Map<String, List<Map<String, Object>>> groupDataForPreviousWeek(String macAddress) {
        LocalDate startOfPreviousWeek = LocalDate.now().with(DayOfWeek.MONDAY).minusWeeks(1);
        LocalDate endOfPreviousWeek = startOfPreviousWeek.plusDays(6);
        return groupDataForPeriod(macAddress, startOfPreviousWeek, endOfPreviousWeek);
    }

    @Override
    public Map<String, List<Map<String, Object>>> groupDataForPeriod(String macAddress, LocalDate startDate, LocalDate endDate) {
        return sensorDataService.getSensorDataByMacAddress(macAddress).stream()
                .filter(sensorData -> sensorData instanceof LpgLevelInfo)
                .map(sensorData -> (LpgLevelInfo) sensorData)
                .filter(lpgLevelInfo -> {
                    LocalDate registeredDate = lpgLevelInfo.getRegisteredTime().toLocalDate();
                    return !registeredDate.isBefore(startDate) && !registeredDate.isAfter(endDate);
                })
                .collect(Collectors.groupingBy(
                        lpgLevelInfo -> lpgLevelInfo.getRegisteredTime().toLocalDate().toString(),
                        Collectors.mapping(lpgLevelInfo -> {
                            Map<String, Object> dataPoint = new HashMap<>();
                            dataPoint.put("time", lpgLevelInfo.getRegisteredTime().toLocalTime().toString());
                            dataPoint.put("lpgLevel", lpgLevelInfo.getLpgLevel());
                            return dataPoint;
                        }, Collectors.toList())
                ));
    }

    @Override
    public Map<String, Double> groupDataForPreviousMonth(String macAddress, LocalDate month) {
        Map<LocalDate, List<Double>> monthlyLpgLevel = new HashMap<>();

        for (SensorData sensorData : sensorDataService.getSensorDataByMacAddress(macAddress)) {
            if (sensorData instanceof LpgLevelInfo lpgLevelInfo) {
                LocalDate date = lpgLevelInfo.getRegisteredTime().toLocalDate();
                if (date.getYear() == month.getYear() && date.getMonth() == month.getMonth()) {
                    monthlyLpgLevel.computeIfAbsent(date, k -> new ArrayList<>()).add(lpgLevelInfo.getLpgLevel());
                }
            }
        }

        return monthlyLpgLevel.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toString(),
                        entry -> entry.getValue().stream()
                                .mapToDouble(Double::doubleValue)
                                .average()
                                .orElse(0.0)
                ));
    }
}
