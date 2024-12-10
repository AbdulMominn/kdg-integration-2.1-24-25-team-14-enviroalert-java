package be.kdg.enviroalert.service.Graphs;

import be.kdg.enviroalert.domain.COLevelInfo;
import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.service.SensorDataService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsDataCoLevel implements StatisticsDataService {

    private final SensorDataService sensorDataService;

    public StatisticsDataCoLevel(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }

    @Override
    public Map<String, Object> analyzeAndPrepareData(String macAddress) {
        Map<String, List<Map<String, Object>>> todayCOData = groupDataForToday(macAddress);
        Map<String, Double> currentWeekCOData = calculateWeeklyAverages(macAddress, LocalDate.now().with(DayOfWeek.MONDAY), LocalDate.now().with(DayOfWeek.SUNDAY));
        Map<String, Double> previousWeekCOData = calculateWeeklyAverages(macAddress, LocalDate.now().with(DayOfWeek.MONDAY).minusWeeks(1), LocalDate.now().with(DayOfWeek.SUNDAY).minusWeeks(1));
        Map<String, Double> previousMonthCOData = groupDataForPreviousMonth(macAddress, LocalDate.now().minusMonths(1));

        Map<String, Object> result = new HashMap<>();
        result.put("todayCOData", todayCOData);
        result.put("currentWeekCOData", currentWeekCOData);
        result.put("previousWeekCOData", previousWeekCOData);
        result.put("previousMonthCOData", previousMonthCOData);

        return result;
    }

    @Override
    public Map<String, Double> calculateWeeklyAverages(String macAddress, LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, List<Double>> weeklyCOLevel = new HashMap<>();

        for (SensorData sensorData : sensorDataService.getSensorDataByMacAddress(macAddress)) {
            if (sensorData instanceof COLevelInfo coLevelInfo) {
                LocalDate date = ((COLevelInfo) sensorData).getRegisteredTime().toLocalDate();
                if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                    weeklyCOLevel.computeIfAbsent(date, k -> new ArrayList<>()).add(coLevelInfo.getCOLevel());
                }
            }
        }

        return weeklyCOLevel.entrySet().stream()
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
                .filter(sensorData -> sensorData instanceof COLevelInfo)
                .map(sensorData -> (COLevelInfo) sensorData)
                .filter(coLevelInfo -> {
                    LocalDate registeredDate = coLevelInfo.getRegisteredTime().toLocalDate();
                    return !registeredDate.isBefore(startDate) && !registeredDate.isAfter(endDate);
                })
                .collect(Collectors.groupingBy(
                        coLevelInfo -> coLevelInfo.getRegisteredTime().toLocalDate().toString(),
                        Collectors.mapping(coLevelInfo -> {
                            Map<String, Object> dataPoint = new HashMap<>();
                            dataPoint.put("time", coLevelInfo.getRegisteredTime().toLocalTime().toString());
                            dataPoint.put("coLevel", coLevelInfo.getCOLevel());
                            return dataPoint;
                        }, Collectors.toList())
                ));
    }

    @Override
    public Map<String, Double> groupDataForPreviousMonth(String macAddress, LocalDate month) {
        Map<LocalDate, List<Double>> monthlyCOLevel = new HashMap<>();

        for (SensorData sensorData : sensorDataService.getSensorDataByMacAddress(macAddress)) {
            if (sensorData instanceof COLevelInfo coLevelInfo) {
                LocalDate date = ((COLevelInfo) sensorData).getRegisteredTime().toLocalDate();
                if (date.getYear() == month.getYear() && date.getMonth() == month.getMonth()) {
                    monthlyCOLevel.computeIfAbsent(date, k -> new ArrayList<>()).add(coLevelInfo.getCOLevel());
                }
            }
        }

        return monthlyCOLevel.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toString(),
                        entry -> entry.getValue().stream()
                                .mapToDouble(Double::doubleValue)
                                .average()
                                .orElse(0.0)
                ));
    }
}

