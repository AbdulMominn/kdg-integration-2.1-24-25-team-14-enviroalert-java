package be.kdg.enviroalert.service.Graphs;

import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.service.SensorDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsDataCoLevel implements StatisticsDataService {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsDataCoLevel.class);

    private final SensorDataService sensorDataService;



    public StatisticsDataCoLevel(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }


    @Override
    public Map<String, Object> prepareData(String macAddress) {
        logger.debug("Preparing data for MAC address: {}", macAddress);
        Map<String, Map<String, Double>> todayCoData = groupDataForToday(macAddress);
        Map<String, List<Map<String, Object>>> currentWeekCOData = groupDataForCurrentWeek(macAddress);
        Map<String, List<Map<String, Object>>> previousWeekCoData = groupDataForPreviousWeek(macAddress);
        Map<String, Double> weekAvgCOData = calculateWeeklyAverages(macAddress);
        Map<String, Double> dailyAverages = calculateDailyAverages(macAddress);
        Map<String, Object> result = new HashMap<>();
        result.put("todayCoData", todayCoData);
        result.put("currentWeekCoData", currentWeekCOData);
        result.put("previousWeekCoData", previousWeekCoData);
        result.put("weeklyCoAverages", weekAvgCOData);
        result.put("dailyCoAverages", dailyAverages);
        logger.debug("Data prepared for MAC address: {}", macAddress);
        return result;
    }

    private Map<String, List<Map<String, Object>>> filterCOData(Map<String, List<Map<String, Object>>> data) {
        return data.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .map(map -> map.entrySet().stream()
                                        .filter(e -> "coLevel".equals(e.getKey()))
                                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)))
                                .collect(Collectors.toList())
                ));
    }

    @Override
    public Map<String, List<Map<String, Object>>> groupDataForPeriod(String macAddress, LocalDate startDate, LocalDate endDate) {
        logger.debug("Grouping data for period from {} to {} for MAC address: {}", startDate, endDate, macAddress);
        List<SensorData> results = sensorDataService.getSensorDataByMacAddress(macAddress);
        Map<String, List<Map<String, Object>>> groupedData = results.stream()
                .filter(sensorData -> {
                    LocalDate registeredDate = sensorData.getTimestamp().toLocalDate();
                    return !registeredDate.isBefore(startDate) && !registeredDate.isAfter(endDate);
                })
                .collect(Collectors.groupingBy(
                        sensorData -> sensorData.getTimestamp().toLocalDate().toString(),
                        Collectors.mapping(sensorData -> {
                            Map<String, Object> dataPoint = new HashMap<>();
                            dataPoint.put("time", sensorData.getTimestamp().toLocalTime().toString());
                            dataPoint.put("coLevel", sensorData.getCoLevel());
                            return dataPoint;
                        }, Collectors.toList())
                ));
        return filterCOData(groupedData);
    }

    @Override
    public Map<String, Map<String, Double>> groupDataForToday(String macAddress) {
        LocalDate today = LocalDate.now();
        logger.debug("Grouping data for today ({}), for MAC address: {}", today, macAddress);
        Map<String, List<SensorData>> results = sensorDataService.getSensorDataByMacAddress(macAddress).stream()
                .filter(sensorData -> sensorData.getTimestamp().toLocalDate().equals(today))
                .collect(Collectors.groupingBy(sensorData -> sensorData.getTimestamp().toLocalTime().toString()));
        Map<String, Map<String, Double>> groupedData = results.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> {
                            Map<String, Double> coLevelMap = new HashMap<>();
                            entry.getValue().forEach(sensorData -> {
                                coLevelMap.put("coLevel", sensorData.getCoLevel());
                            });
                            return coLevelMap;
                        }
                ));

        logger.debug("Filtered CO data for today: {}", groupedData);
        return groupedData;
    }



    @Override
    public Map<String, List<Map<String, Object>>> groupDataForCurrentWeek(String macAddress) {
        LocalDate startOfWeek = LocalDate.now().with(DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);

        logger.debug("Grouping data for the current week from {} to {} for MAC address: {}", startOfWeek, endOfWeek, macAddress);

        Map<String, List<Map<String, Object>>> groupedData = groupDataForPeriod(macAddress, startOfWeek, endOfWeek);
        logger.debug("Grouped data for the current week: {}", groupedData);

        return groupedData;
    }


    @Override
    public Map<String, List<Map<String, Object>>> groupDataForPreviousWeek(String macAddress) {
        LocalDate startOfPreviousWeek = LocalDate.now().with(DayOfWeek.MONDAY).minusWeeks(1);
        LocalDate endOfPreviousWeek = startOfPreviousWeek.plusDays(6);

        logger.debug("Grouping data for the previous week from {} to {} for MAC address: {}", startOfPreviousWeek, endOfPreviousWeek, macAddress);

        Map<String, List<Map<String, Object>>> groupedData = groupDataForPeriod(macAddress, startOfPreviousWeek, endOfPreviousWeek);

        logger.debug("Grouped data for the previous week: {}", groupedData);

        return groupedData;
    }

    @Override
    public Map<String, Double> calculateWeeklyAverages(String macAddress) {
        logger.debug("Calculating monthly averages for MAC address: {}", macAddress);
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());
        int daysInMonth = today.lengthOfMonth();
        int daysInWeek = 7;
        Map<String, List<Map<String, Object>>> monthlyData = groupDataForPeriod(macAddress, firstDayOfMonth, lastDayOfMonth);

        Map<Integer, List<Double>> weekCOLevels = new HashMap<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : monthlyData.entrySet()) {
            LocalDate date = LocalDate.parse(entry.getKey());
            int dayOfMonth = date.getDayOfMonth();
            int weekOfMonth = (dayOfMonth - 1) / daysInWeek + 1;
            if (weekOfMonth > (daysInMonth / daysInWeek) + (daysInMonth % daysInWeek > 0 ? 1 : 0)) {
                weekOfMonth = (daysInMonth / daysInWeek) + (daysInMonth % daysInWeek > 0 ? 1 : 0);
            }

            for (Map<String, Object> dataPoint : entry.getValue()) {
                Double coLevel = (Double) dataPoint.get("coLevel");
                weekCOLevels.computeIfAbsent(weekOfMonth, k -> new ArrayList<>()).add(coLevel);
            }
        }

        Map<String, Double> weeklyAverages = new HashMap<>();
        for (Map.Entry<Integer, List<Double>> weekEntry : weekCOLevels.entrySet()) {
            Double average = weekEntry.getValue().stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0.0);
            weeklyAverages.put("Week " + weekEntry.getKey(), average);
        }

        logger.debug("Monthly weekly averages calculated: {}", weeklyAverages);
        return weeklyAverages;
    }

    @Override
    public Map<String, Double> calculateDailyAverages(String macAddress) {
        logger.debug("Calculating daily averages for MAC address: {}", macAddress);
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());
        Map<String, List<Map<String, Object>>> monthlyData = groupDataForPeriod(macAddress, firstDayOfMonth, lastDayOfMonth);
        Map<String, Double> dailyAverages = new HashMap<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : monthlyData.entrySet()) {
            LocalDate date = LocalDate.parse(entry.getKey());
            double dailyAverage = entry.getValue().stream()
                    .mapToDouble(dataPoint -> (Double) dataPoint.get("coLevel"))
                    .average()
                    .orElse(0.0);
            dailyAverages.put(date.toString(), dailyAverage);
        }
        logger.debug("Calculated daily averages for the month: {}", dailyAverages);
        return dailyAverages;
    }
}
