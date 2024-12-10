package be.kdg.enviroalert.service.Graphs;

import be.kdg.enviroalert.domain.SmokeLevelInfo;
import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.service.SensorDataService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsDataSmokeLevel implements StatisticsDataService {

    private final SensorDataService sensorDataService;

    public StatisticsDataSmokeLevel(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }

    @Override
    public Map<String, Object> analyzeAndPrepareData(String macAddress) {
        Map<String, List<Map<String, Object>>> todaySmokeData = groupDataForToday(macAddress);
        Map<String, Double> currentWeekSmokeData = calculateWeeklyAverages(macAddress, LocalDate.now().with(DayOfWeek.MONDAY), LocalDate.now().with(DayOfWeek.SUNDAY));
        Map<String, Double> previousWeekSmokeData = calculateWeeklyAverages(macAddress, LocalDate.now().with(DayOfWeek.MONDAY).minusWeeks(1), LocalDate.now().with(DayOfWeek.SUNDAY).minusWeeks(1));
        Map<String, Double> previousMonthSmokeData = groupDataForPreviousMonth(macAddress, LocalDate.now().minusMonths(1));

        Map<String, Object> result = new HashMap<>();
        result.put("todaySmokeData", todaySmokeData);
        result.put("currentWeekSmokeData", currentWeekSmokeData);
        result.put("previousWeekSmokeData", previousWeekSmokeData);
        result.put("previousMonthSmokeData", previousMonthSmokeData);

        return result;
    }

    @Override
    public Map<String, Double> calculateWeeklyAverages(String macAddress, LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, List<Double>> weeklySmokeLevel = new HashMap<>();

        for (SensorData sensorData : sensorDataService.getSensorDataByMacAddress(macAddress)) {
            if (sensorData instanceof SmokeLevelInfo smokeLevelInfo) {
                LocalDate date = smokeLevelInfo.getRegisteredTime().toLocalDate();
                if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                    weeklySmokeLevel.computeIfAbsent(date, k -> new ArrayList<>()).add(smokeLevelInfo.getSmokeLevel());
                }
            }
        }

        return weeklySmokeLevel.entrySet().stream()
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
                .filter(sensorData -> sensorData instanceof SmokeLevelInfo)
                .map(sensorData -> (SmokeLevelInfo) sensorData)
                .filter(smokeLevelInfo -> {
                    LocalDate registeredDate = smokeLevelInfo.getRegisteredTime().toLocalDate();
                    return !registeredDate.isBefore(startDate) && !registeredDate.isAfter(endDate);
                })
                .collect(Collectors.groupingBy(
                        smokeLevelInfo -> smokeLevelInfo.getRegisteredTime().toLocalDate().toString(),
                        Collectors.mapping(smokeLevelInfo -> {
                            Map<String, Object> dataPoint = new HashMap<>();
                            dataPoint.put("time", smokeLevelInfo.getRegisteredTime().toLocalTime().toString());
                            dataPoint.put("smokeLevel", smokeLevelInfo.getSmokeLevel());
                            return dataPoint;
                        }, Collectors.toList())
                ));
    }

    @Override
    public Map<String, Double> groupDataForPreviousMonth(String macAddress, LocalDate month) {
        Map<LocalDate, List<Double>> monthlySmokeLevel = new HashMap<>();

        for (SensorData sensorData : sensorDataService.getSensorDataByMacAddress(macAddress)) {
            if (sensorData instanceof SmokeLevelInfo smokeLevelInfo) {
                LocalDate date = smokeLevelInfo.getRegisteredTime().toLocalDate();
                if (date.getYear() == month.getYear() && date.getMonth() == month.getMonth()) {
                    monthlySmokeLevel.computeIfAbsent(date, k -> new ArrayList<>()).add(smokeLevelInfo.getSmokeLevel());
                }
            }
        }

        return monthlySmokeLevel.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toString(),
                        entry -> entry.getValue().stream()
                                .mapToDouble(Double::doubleValue)
                                .average()
                                .orElse(0.0)
                ));
    }
}
