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
public class StatisticsDataLpg implements StatisticsDataService {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsDataLpg.class);
    private final SensorDataService sensorDataService;

    public StatisticsDataLpg(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }

    /**
     * Groups LPG data for a given period (from startDate to endDate) for a specific MAC address.
     * @param macAddress the MAC address for which data needs to be grouped
     * @param startDate the start date of the period
     * @param endDate the end date of the period
     * @return a map with date as the key and list of data points as value
     */
    @Override
    public Map<String, List<Map<String, Object>>> groupDataForPeriod(String macAddress, LocalDate startDate, LocalDate endDate) {
        logger.debug("Grouping LPG data for period from {} to {} for MAC address: {}", startDate, endDate, macAddress);
        List<SensorData> results = sensorDataService.getSensorDataByMacAddress(macAddress);
        Map<String, List<Map<String, Object>>> groupedData = results.stream().filter(sensorData -> {
            LocalDate registeredDate = sensorData.getTimestamp().toLocalDate();
            return !registeredDate.isBefore(startDate) && !registeredDate.isAfter(endDate);
        }).collect(Collectors.groupingBy(sensorData -> sensorData.getTimestamp().toLocalDate().toString(), Collectors.mapping(sensorData -> {
            Map<String, Object> dataPoint = new HashMap<>();
            dataPoint.put("time", sensorData.getTimestamp().toLocalTime().toString());
            dataPoint.put("lpgLevel", sensorData.getLpgLevel());
            return dataPoint;
        }, Collectors.toList())));
        return groupedData;
    }

    /**
     * Groups LPG data for today (current date) for a specific MAC address.
     * @param macAddress the MAC address for which data needs to be grouped
     * @return a list of data points (time and LPG level) for today
     */

    @Override
    public List<Map<String, Object>> groupDataForToday(String macAddress) {
        LocalDate today = LocalDate.now();
        logger.debug("Grouping LPG data for today ({}), for MAC address: {}", today, macAddress);
        List<Map<String, Object>> todayLpgData = sensorDataService.getSensorDataByMacAddress(macAddress).stream().filter(sensorData -> sensorData.getTimestamp().toLocalDate().equals(today)).map(sensorData -> {
            Map<String, Object> dataPoint = new HashMap<>();
            dataPoint.put("time", sensorData.getTimestamp().toLocalTime().toString());
            dataPoint.put("lpgLevel", sensorData.getLpgLevel());
            return dataPoint;
        }).collect(Collectors.toList());
        logger.debug("Filtered LPG data for today: {}", todayLpgData);
        return todayLpgData;
    }

    /**
     * Calculates the weekly average LPG levels for a given MAC address.
     * @param macAddress the MAC address for which the averages are calculated
     * @return a list of weekly average LPG levels
     */

    @Override
    public List<Map<String, Object>> calculateWeeklyAverages(String macAddress) {
        logger.debug("Calculating weekly LPG averages for MAC address: {}", macAddress);
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());
        int daysInMonth = today.lengthOfMonth();
        int daysInWeek = 7;
        Map<String, List<Map<String, Object>>> monthlyData = groupDataForPeriod(macAddress, firstDayOfMonth, lastDayOfMonth);
        Map<Integer, List<Double>> weekLpgLevels = new HashMap<>();
        // Process the monthly data and group by week
        for (Map.Entry<String, List<Map<String, Object>>> entry : monthlyData.entrySet()) {
            LocalDate date = LocalDate.parse(entry.getKey());
            int dayOfMonth = date.getDayOfMonth();
            int weekOfMonth = (dayOfMonth - 1) / daysInWeek + 1;
            // Ensure correct week number is calculated
            if (weekOfMonth > (daysInMonth / daysInWeek) + (daysInMonth % daysInWeek > 0 ? 1 : 0)) {
                weekOfMonth = (daysInMonth / daysInWeek) + (daysInMonth % daysInWeek > 0 ? 1 : 0);
            }
            // Collect LPG levels for each week
            for (Map<String, Object> dataPoint : entry.getValue()) {
                Double lpgLevel = (Double) dataPoint.get("lpgLevel");
                weekLpgLevels.computeIfAbsent(weekOfMonth, k -> new ArrayList<>()).add(lpgLevel);
            }
        }
        // Calculate average LPG level for each week
        List<Map<String, Object>> weeklyAverages = new ArrayList<>();
        for (Map.Entry<Integer, List<Double>> weekEntry : weekLpgLevels.entrySet()) {
            Double average = weekEntry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);

            Map<String, Object> weekData = new HashMap<>();
            weekData.put("week", "Week " + weekEntry.getKey());
            weekData.put("averageLpgLevel", average);
            weeklyAverages.add(weekData);
        }
        logger.debug("Weekly LPG averages calculated: {}", weeklyAverages);
        return weeklyAverages;
    }

    /**
     * Calculates the daily average LPG levels for a given MAC address.
     * @param macAddress the MAC address for which the averages are calculated
     * @return a list of daily average LPG levels
     */

    @Override
    public List<Map<String, Object>> calculateDailyAverages(String macAddress) {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        LocalDate lastDayOfMonth = today.withDayOfMonth(today.lengthOfMonth());
        // Group data for the entire month
        Map<String, List<Map<String, Object>>> monthlyData = groupDataForPeriod(macAddress, firstDayOfMonth, lastDayOfMonth);
        // Calculate the daily averages
        List<Map<String, Object>> dailyAverages = new ArrayList<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : monthlyData.entrySet()) {
            LocalDate date = LocalDate.parse(entry.getKey());
            double dailyAverage = entry.getValue().stream().mapToDouble(dataPoint -> (Double) dataPoint.get("lpgLevel")).average().orElse(0.0);
            Map<String, Object> dataPoint = new HashMap<>();
            dataPoint.put("date", date.toString());
            dataPoint.put("average", dailyAverage);
            dailyAverages.add(dataPoint);
        }
        return dailyAverages;
    }

    /**
     * Prepares data for a radar chart showing LPG levels for each day of the current week.
     * @param macAddress the MAC address for which data is prepared
     * @return a list of daily LPG levels for radar chart
     */

    @Override
    public List<Map<String, Object>> prepareRadarChartData(String macAddress) {
        LocalDate startOfWeek = LocalDate.now().with(DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);
        logger.debug("Grouping data for the current week from {} to {} for MAC address: {}", startOfWeek, endOfWeek, macAddress);
        // Group data for the current week
        Map<String, List<Map<String, Object>>> weekData = groupDataForPeriod(macAddress, startOfWeek, endOfWeek);
        // Prepare radar chart data
        List<Map<String, Object>> radarChartData = new ArrayList<>();
        List<DayOfWeek> daysOfWeek = Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
        for (DayOfWeek day : daysOfWeek) {
            LocalDate currentDay = startOfWeek.with(day);
            String dayKey = currentDay.toString();
            List<Map<String, Object>> dailyData = weekData.getOrDefault(dayKey, new ArrayList<>());
            logger.debug("Data for {} ({}): {}", day.name(), currentDay, dailyData);
            double averageLpgLevel = dailyData.isEmpty() ? 0.0 : dailyData.stream().mapToDouble(data -> (double) data.get("lpgLevel")).average().orElse(0.0);
            logger.debug("Average LPG level for {}: {}", day.name(), averageLpgLevel);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("day", day.name());
            dayData.put("lpgLevel", averageLpgLevel);
            radarChartData.add(dayData);
        }
        logger.debug("Final radar chart data for LPG: {}", radarChartData);
        return radarChartData;
    }

    /**
     * Prepares data for a polar chart showing LPG levels for each day of the previous week.
     * @param macAddress the MAC address for which data is prepared
     * @return a list of daily LPG levels for the previous week's polar chart
     */
    @Override
    public List<Map<String, Object>> preparePolarChartData(String macAddress) {
        LocalDate startOfPreviousWeek = LocalDate.now().minusWeeks(1).with(DayOfWeek.MONDAY);
        LocalDate endOfPreviousWeek = startOfPreviousWeek.plusDays(6);
        logger.debug("Grouping data for the previous week from {} to {} for MAC address: {}", startOfPreviousWeek, endOfPreviousWeek, macAddress);


        // Group data for the previous week
        Map<String, List<Map<String, Object>>> weekData = groupDataForPeriod(macAddress, startOfPreviousWeek, endOfPreviousWeek);

        // Prepare polar chart data
        List<Map<String, Object>> polarChartData = new ArrayList<>();
        List<DayOfWeek> daysOfWeek = Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
        for (DayOfWeek day : daysOfWeek) {
            LocalDate currentDay = startOfPreviousWeek.with(day);
            String dayKey = currentDay.toString();
            List<Map<String, Object>> dailyData = weekData.getOrDefault(dayKey, new ArrayList<>());
            double averageLpgLevel = dailyData.isEmpty() ? 0.0 : dailyData.stream().mapToDouble(data -> (double) data.get("lpgLevel")).average().orElse(0.0);
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("day", day.name());
            dayData.put("lpgLevel", averageLpgLevel);
            polarChartData.add(dayData);
        }

        return polarChartData;
    }


}
