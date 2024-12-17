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
        return groupedData;
    }

    @Override
    public List<Map<String, Object>> groupDataForToday(String macAddress) {
        LocalDate today = LocalDate.now();
        logger.debug("Grouping data for today ({}), for MAC address: {}", today, macAddress);
        List<Map<String, Object>> todayCoData = sensorDataService.getSensorDataByMacAddress(macAddress).stream()
                .filter(sensorData -> sensorData.getTimestamp().toLocalDate().equals(today))
                .map(sensorData -> {
                    Map<String, Object> dataPoint = new HashMap<>();
                    dataPoint.put("time", sensorData.getTimestamp().toLocalTime().toString());
                    dataPoint.put("coLevel", sensorData.getCoLevel());
                    return dataPoint;
                })
                .collect(Collectors.toList());
        logger.debug("Filtered CO data for today: {}", todayCoData);
        return todayCoData;
    }

    @Override
    public List<Map<String, Object>> calculateWeeklyAverages(String macAddress) {
        logger.debug("Calculating weekly CO averages for MAC address: {}", macAddress);
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());
        int daysInMonth = today.lengthOfMonth();
        int daysInWeek = 7;
        Map<String, List<Map<String, Object>>> monthlyData = groupDataForPeriod(macAddress, firstDayOfMonth, lastDayOfMonth);
        Map<Integer, List<Double>> weekCoLevels = new HashMap<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : monthlyData.entrySet()) {
            LocalDate date = LocalDate.parse(entry.getKey());
            int dayOfMonth = date.getDayOfMonth();
            int weekOfMonth = (dayOfMonth - 1) / daysInWeek + 1;
            if (weekOfMonth > (daysInMonth / daysInWeek) + (daysInMonth % daysInWeek > 0 ? 1 : 0)) {
                weekOfMonth = (daysInMonth / daysInWeek) + (daysInMonth % daysInWeek > 0 ? 1 : 0);
            }
            for (Map<String, Object> dataPoint : entry.getValue()) {
                Double coLevel = (Double) dataPoint.get("coLevel");
                weekCoLevels.computeIfAbsent(weekOfMonth, k -> new ArrayList<>()).add(coLevel);
            }
        }
        List<Map<String, Object>> weeklyAverages = new ArrayList<>();
        for (Map.Entry<Integer, List<Double>> weekEntry : weekCoLevels.entrySet()) {
            Double average = weekEntry.getValue().stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0.0);
            Map<String, Object> weekData = new HashMap<>();
            weekData.put("week", "Week " + weekEntry.getKey());
            weekData.put("averageCoLevel", average);
            weeklyAverages.add(weekData);
        }
        logger.debug("Weekly CO averages calculated: {}", weeklyAverages);
        return weeklyAverages;
    }


    @Override
    public List<Map<String, Object>> calculateDailyAverages(String macAddress) {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());
        Map<String, List<Map<String, Object>>> monthlyData = groupDataForPeriod(macAddress, firstDayOfMonth, lastDayOfMonth);
        List<Map<String, Object>> dailyAverages = new ArrayList<>();

        for (Map.Entry<String, List<Map<String, Object>>> entry : monthlyData.entrySet()) {
            LocalDate date = LocalDate.parse(entry.getKey());
            double dailyAverage = entry.getValue().stream()
                    .mapToDouble(dataPoint -> (Double) dataPoint.get("coLevel"))
                    .average()
                    .orElse(0.0);
            Map<String, Object> dataPoint = new HashMap<>();
            dataPoint.put("date", date.toString());
            dataPoint.put("average", dailyAverage);
            dailyAverages.add(dataPoint);
        }
        return dailyAverages;
    }


    @Override
    public List<Map<String, Object>> prepareRadarChartData(String macAddress) {
        LocalDate startOfWeek = LocalDate.now().with(DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);
        logger.debug("Grouping data for the current week from {} to {} for MAC address: {}", startOfWeek, endOfWeek, macAddress);
        Map<String, List<Map<String, Object>>> weekData = groupDataForPeriod(macAddress, startOfWeek, endOfWeek);
        logger.debug("Raw grouped data for the week: {}", weekData);
        List<Map<String, Object>> radarChartData = new ArrayList<>();
        List<DayOfWeek> daysOfWeek = Arrays.asList(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
        for (DayOfWeek day : daysOfWeek) {
            LocalDate currentDay = startOfWeek.with(day);
            String dayKey = currentDay.toString();
            List<Map<String, Object>> dailyData = weekData.getOrDefault(dayKey, new ArrayList<>());
            logger.debug("Data for {} ({}): {}", day.name(), currentDay, dailyData);
            double averageCoLevel = dailyData.isEmpty()
                    ? 0.0
                    : dailyData.stream()
                    .mapToDouble(data -> (double) data.get("coLevel"))
                    .average()
                    .orElse(0.0);
            logger.debug("Average CO level for {}: {}", day.name(), averageCoLevel);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("day", day.name());
            dayData.put("coLevel", averageCoLevel);
            radarChartData.add(dayData);
        }
        logger.debug("Final radar chart data: {}", radarChartData);
        return radarChartData;
    }


    @Override
    public List<Map<String, Object>> preparePolarChartData(String macAddress) {
        LocalDate startOfPreviousWeek = LocalDate.now().minusWeeks(1).with(DayOfWeek.MONDAY);
        LocalDate endOfPreviousWeek = startOfPreviousWeek.plusDays(6);
        logger.debug("Grouping data for the previous week from {} to {} for MAC address: {}", startOfPreviousWeek, endOfPreviousWeek, macAddress);
        Map<String, List<Map<String, Object>>> weekData = groupDataForPeriod(macAddress, startOfPreviousWeek, endOfPreviousWeek);
        List<Map<String, Object>> polarChartData = new ArrayList<>();
        List<DayOfWeek> daysOfWeek = Arrays.asList(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
        for (DayOfWeek day : daysOfWeek) {
            LocalDate currentDay = startOfPreviousWeek.with(day);
            String dayKey = currentDay.toString();
            List<Map<String, Object>> dailyData = weekData.getOrDefault(dayKey, new ArrayList<>());
            double averageCoLevel = dailyData.isEmpty()
                    ? 0.0
                    : dailyData.stream()
                    .mapToDouble(data -> (double) data.get("coLevel"))
                    .average()
                    .orElse(0.0);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("day", day.name());
            dayData.put("coLevel", averageCoLevel);
            polarChartData.add(dayData);
        }
        return polarChartData;
    }
}
