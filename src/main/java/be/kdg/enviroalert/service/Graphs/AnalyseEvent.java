package be.kdg.enviroalert.service.Graphs;

import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.service.SensorDataService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class AnalyseEvent implements StatisticsDataService {

    private final SensorDataService sensorDataService;

    public AnalyseEvent(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }

    @Override
    public Map<String, Object> analyzeAndPrepareData(String macAddress) {
        Map<String, List<Map<String, Object>>> todayData = groupDataForToday(macAddress);
        String currentAlertLevel = analyzeCurrentAlertLevel(macAddress);

        Map<String, Object> currentDayAlert = prepareAlertDataForDisplay(macAddress, "today");
        Map<String, Object> currentWeekAlert = prepareAlertDataForDisplay(macAddress, "currentWeek");
        Map<String, Object> previousWeekAlert = prepareAlertDataForDisplay(macAddress, "previousWeek");
        Map<String, Object> previousMonthAlert = prepareAlertDataForDisplay(macAddress, "previousMonth");

        Map<String, Double> currentWeekData = calculateWeeklyAverages(macAddress, LocalDate.now().with(DayOfWeek.MONDAY), LocalDate.now().with(DayOfWeek.SUNDAY));
        Map<String, Double> previousWeekData = calculateWeeklyAverages(macAddress, LocalDate.now().with(DayOfWeek.MONDAY).minusWeeks(1), LocalDate.now().with(DayOfWeek.SUNDAY).minusWeeks(1));
        Map<String, Double> previousMonthData = groupDataForPreviousMonth(macAddress, LocalDate.now().minusMonths(1));

        Map<String, Object> result = new HashMap<>();
        result.put("todayAlertData", todayData);

        result.put("currentDayAlert", currentDayAlert);
        result.put("currentWeekAlert", currentWeekAlert);
        result.put("previousWeekAlert", previousWeekAlert);
        result.put("previousMonthAlert", previousMonthAlert);

        result.put("currentAlertLevel", currentAlertLevel);

        result.put("currentWeekData", currentWeekData);
        result.put("previousWeekData", previousWeekData);
        result.put("previousMonthData", previousMonthData);

        return result;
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
    public Map<String, Double> groupDataForPreviousMonth(String macAddress, LocalDate month) {
        Map<LocalDate, List<Double>> monthlyLevels = new HashMap<>();

        for (SensorData sensorData : sensorDataService.getSensorDataByMacAddress(macAddress)) {
            LocalDateTime timestamp = sensorData.getTimestamp();
            if (timestamp.toLocalDate().getYear() == month.getYear() && timestamp.toLocalDate().getMonth() == month.getMonth()) {
                monthlyLevels.computeIfAbsent(timestamp.toLocalDate(), k -> new ArrayList<>()).add(sensorData.getCoLevel());
                monthlyLevels.computeIfAbsent(timestamp.toLocalDate(), k -> new ArrayList<>()).add(sensorData.getSmokeLevel());
                monthlyLevels.computeIfAbsent(timestamp.toLocalDate(), k -> new ArrayList<>()).add(sensorData.getLpgLevel());
            }
        }
        return monthlyLevels.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toString(),
                        entry -> entry.getValue().stream()
                                .mapToDouble(Double::doubleValue)
                                .sum()
                ));
    }

    @Override
    public Map<String, List<Map<String, Object>>> groupDataForPeriod(String macAddress, LocalDate startDate, LocalDate endDate) {
        return sensorDataService.getSensorDataByMacAddress(macAddress).stream()
                .filter(sensorData -> !sensorData.getTimestamp().toLocalDate().isBefore(startDate) && !sensorData.getTimestamp().toLocalDate().isAfter(endDate))
                .collect(Collectors.groupingBy(
                        sensorData -> sensorData.getTimestamp().toLocalDate().toString(),
                        Collectors.mapping(sensorData -> {
                            Map<String, Object> dataPoint = new HashMap<>();
                            dataPoint.put("time", sensorData.getTimestamp().toLocalTime().toString());
                            dataPoint.put("coLevel", sensorData.getCoLevel());
                            dataPoint.put("smokeLevel", sensorData.getSmokeLevel());
                            dataPoint.put("lpgLevel", sensorData.getLpgLevel());
                            return dataPoint;
                        }, Collectors.toList())
                ));
    }

    @Override
    public Map<String, Double> calculateWeeklyAverages(String macAddress, LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, List<Double>> weeklyLevels = new HashMap<>();

        for (SensorData sensorData : sensorDataService.getSensorDataByMacAddress(macAddress)) {
            LocalDate date = sensorData.getTimestamp().toLocalDate();
            if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                weeklyLevels.computeIfAbsent(date, k -> new ArrayList<>()).add(sensorData.getCoLevel());
                weeklyLevels.computeIfAbsent(date, k -> new ArrayList<>()).add(sensorData.getSmokeLevel());
                weeklyLevels.computeIfAbsent(date, k -> new ArrayList<>()).add(sensorData.getLpgLevel());
            }
        }

        return weeklyLevels.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> entry.getKey().toString(),
                        entry -> entry.getValue().stream()
                                .mapToDouble(Double::doubleValue)
                                .sum()
                ));
    }

    private String analyzeCurrentAlertLevel(String macAddress) {
        List<SensorData> sensorDataList = sensorDataService.getSensorDataByMacAddress(macAddress);

        if (sensorDataList.size() < 3) {
            return "Not enough data to determine alert level";
        }

        List<SensorData> lastThreeRecords = sensorDataList.subList(sensorDataList.size() - 3, sensorDataList.size());
        double totalCoLevel = lastThreeRecords.stream().mapToDouble(SensorData::getCoLevel).sum();
        double totalSmokeLevel = lastThreeRecords.stream().mapToDouble(SensorData::getSmokeLevel).sum();
        double totalLpgLevel = lastThreeRecords.stream().mapToDouble(SensorData::getLpgLevel).sum();

        if (totalCoLevel < 50 && totalSmokeLevel < 200 && totalLpgLevel < 100) {
            return "Safe";
        } else if (totalCoLevel <= 50 || totalSmokeLevel <= 200 || totalLpgLevel <= 100) {
            return "Warning";
        } else {
            return "Danger";
        }
    }

    private Map<String, Object> prepareAlertDataForDisplay(String macAddress, String timePeriod) {
        LocalDate today = LocalDate.now();
        LocalDate startDate;
        LocalDate endDate;

        switch (timePeriod) {
            case "today":
                startDate = today;
                endDate = today;
                break;
            case "currentWeek":
                startDate = today.with(DayOfWeek.MONDAY);
                endDate = today;
                break;
            case "previousWeek":
                startDate = today.with(DayOfWeek.MONDAY).minusWeeks(1);
                endDate = startDate.with(DayOfWeek.SUNDAY);
                break;
            case "previousMonth":
                startDate = today.minusMonths(1);
                endDate = today.minusMonths(1).withDayOfMonth(today.lengthOfMonth());
                break;
            default:
                throw new IllegalArgumentException("Unknown time period: " + timePeriod);
        }

        Map<String, List<Map<String, Object>>> periodData = groupDataForPeriod(macAddress, startDate, endDate);

        Map<String, Object> alertData = new HashMap<>();
        alertData.put("timePeriod", timePeriod);
        alertData.put("sensorData", periodData);

        return alertData;
    }
}
