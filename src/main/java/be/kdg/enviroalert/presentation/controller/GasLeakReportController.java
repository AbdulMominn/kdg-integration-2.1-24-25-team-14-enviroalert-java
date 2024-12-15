package be.kdg.enviroalert.presentation.controller;

import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.service.Graphs.*;
import be.kdg.enviroalert.service.SensorDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.ui.Model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class GasLeakReportController {

    private static final Logger logger = LoggerFactory.getLogger(GasLeakReportController.class); // Logger instance

    private final SensorDataService sensorDataService;
    private final StatisticsDataCoLevel statisticsDataCoLevel;
    private final StatisticsDataLpg statisticsDataLpg;
    private final StatisticsDataSmoke statisticsDataSmoke;

    public GasLeakReportController(SensorDataService sensorDataService, StatisticsDataCoLevel statisticsDataCoLevel, StatisticsDataLpg statisticsDataLpg, StatisticsDataSmoke statisticsDataSmoke) {
        this.sensorDataService = sensorDataService;
        this.statisticsDataCoLevel = statisticsDataCoLevel;
        this.statisticsDataLpg = statisticsDataLpg;
        this.statisticsDataSmoke = statisticsDataSmoke;
    }

    @GetMapping("/GasLeakReports/{macAddress}")
    public String showReportsPage(@PathVariable String macAddress, Model model) {
        logger.info("Fetching reports for MAC Address: {}", macAddress);

        try {
            // Fetch sensor data by MAC Address
            List<SensorData> sensorData = sensorDataService.getSensorDataByMacAddress(macAddress);

            // Get today's CO data
            Map<String, Map<String, Double>> coData = statisticsDataCoLevel.groupDataForToday(macAddress);
            List<Map<String, Object>> todayCoData = coData.entrySet().stream()
                    .map(entry -> {
                        Map<String, Object> dataPoint = new HashMap<>();
                        dataPoint.put("time", entry.getKey());
                        dataPoint.put("coLevel", entry.getValue().get("coLevel"));
                        return dataPoint;
                    })
                    .collect(Collectors.toList());
            model.addAttribute("todayCoData", todayCoData);

            Map<String, Map<String, Double>> lpgData = statisticsDataLpg.groupDataForToday(macAddress);
            List<Map<String, Object>> todayLpgData = lpgData.entrySet().stream()
                    .map(entry -> {
                        Map<String, Object> dataPoint = new HashMap<>();
                        dataPoint.put("time", entry.getKey());
                        dataPoint.put("lpgLevel", entry.getValue().get("lpgLevel"));
                        return dataPoint;
                    })
                    .collect(Collectors.toList());
            model.addAttribute("todayLpgData", todayLpgData);

            Map<String, Map<String, Double>> smokeData = statisticsDataSmoke.groupDataForToday(macAddress);
            List<Map<String, Object>> todaySmokeData = smokeData.entrySet().stream()
                    .map(entry -> {
                        Map<String, Object> dataPoint = new HashMap<>();
                        dataPoint.put("time", entry.getKey());
                        dataPoint.put("smokeLevel", entry.getValue().get("smokeLevel"));
                        return dataPoint;
                    })
                    .collect(Collectors.toList());
            model.addAttribute("todaySmokeData", todaySmokeData);


            Map<String, Double> weeklyCoAverages = statisticsDataCoLevel.calculateWeeklyAverages(macAddress);
            List<Map<String, Object>> weeklyCoAverageList = weeklyCoAverages.entrySet().stream()
                    .map(entry -> {
                        Map<String, Object> dataPoint = new HashMap<>();
                        dataPoint.put("week", entry.getKey());
                        dataPoint.put("averageCoLevel", entry.getValue());
                        return dataPoint;
                    })
                    .collect(Collectors.toList());
            model.addAttribute("weeklyCoAverageList", weeklyCoAverageList);

            Map<String, Double> weeklyLpgAverages = statisticsDataLpg.calculateWeeklyAverages(macAddress);
            List<Map<String, Object>> weeklyLpgAverageList = weeklyLpgAverages.entrySet().stream()
                    .map(entry -> {
                        Map<String, Object> dataPoint = new HashMap<>();
                        dataPoint.put("week", entry.getKey());
                        dataPoint.put("averageLpgLevel", entry.getValue());
                        return dataPoint;
                    })
                    .collect(Collectors.toList());
            model.addAttribute("weeklyLpgAverageList", weeklyLpgAverageList);

            Map<String, Double> weeklySmokeAverages = statisticsDataSmoke.calculateWeeklyAverages(macAddress);
            List<Map<String, Object>> weeklySmokeAverageList = weeklySmokeAverages.entrySet().stream()
                    .map(entry -> {
                        Map<String, Object> dataPoint = new HashMap<>();
                        dataPoint.put("week", entry.getKey());
                        dataPoint.put("averageSmokeLevel", entry.getValue());
                        return dataPoint;
                    })
                    .collect(Collectors.toList());
            model.addAttribute("weeklySmokeAverageList", weeklySmokeAverageList);



        } catch (Exception e) {
            logger.error("Error fetching data for MAC Address: {}", macAddress, e);
        }

        return "gasLeakReports";  // Thymeleaf template for the reports page
    }
}
