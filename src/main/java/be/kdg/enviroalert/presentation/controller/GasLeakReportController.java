package be.kdg.enviroalert.presentation.controller;

import be.kdg.enviroalert.domain.PredictedData;
import be.kdg.enviroalert.service.Graphs.*;
import be.kdg.enviroalert.service.PredictedDataService;
import be.kdg.enviroalert.service.SensorDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.ui.Model;
import java.util.List;
import java.util.Map;

@Controller
public class GasLeakReportController {

    private static final Logger logger = LoggerFactory.getLogger(GasLeakReportController.class);
    private final PredictedDataService predictedDataService;
    private final SensorDataService sensorDataService;
    private final StatisticsDataCoLevel statisticsDataCoLevel;
    private final StatisticsDataLpg statisticsDataLpg;
    private final StatisticsDataSmoke statisticsDataSmoke;

    public GasLeakReportController(PredictedDataService predictedDataService, SensorDataService sensorDataService, StatisticsDataCoLevel statisticsDataCoLevel, StatisticsDataLpg statisticsDataLpg, StatisticsDataSmoke statisticsDataSmoke) {
        this.predictedDataService = predictedDataService;
        this.sensorDataService = sensorDataService;
        this.statisticsDataCoLevel = statisticsDataCoLevel;
        this.statisticsDataLpg = statisticsDataLpg;
        this.statisticsDataSmoke = statisticsDataSmoke;
    }

    @GetMapping("/GasLeakReports/{macAddress}")
    public String showReportsPage(@PathVariable String macAddress, Model model) {
        logger.info("Fetching reports for MAC Address: {}", macAddress);

        try {
            // Fetch today's data for CO, LPG, and Smoke
            List<Map<String, Object>> todayCoData = statisticsDataCoLevel.groupDataForToday(macAddress);
            model.addAttribute("todayCoData", todayCoData);
            List<Map<String, Object>> todayLpgData = statisticsDataLpg.groupDataForToday(macAddress);
            model.addAttribute("todayLpgData", todayLpgData);
            List<Map<String, Object>> todaySmokeData = statisticsDataSmoke.groupDataForToday(macAddress);
            model.addAttribute("todaySmokeData", todaySmokeData);
            // Fetch weekly averages for CO, LPG, and Smoke
            List<Map<String, Object>> weeklyCoAverages = statisticsDataCoLevel.calculateWeeklyAverages(macAddress);
            List<Map<String, Object>> weeklyLpgAverages = statisticsDataLpg.calculateWeeklyAverages(macAddress);
            List<Map<String, Object>> weeklySmokeAverages = statisticsDataSmoke.calculateWeeklyAverages(macAddress);
            model.addAttribute("weeklyCoAverageList", weeklyCoAverages);
            model.addAttribute("weeklyLpgAverageList", weeklyLpgAverages);
            model.addAttribute("weeklySmokeAverageList", weeklySmokeAverages);
            // Fetch daily averages for CO, LPG, and Smoke
            List<Map<String, Object>> dailyAverageCoList = statisticsDataCoLevel.calculateDailyAverages(macAddress);
            model.addAttribute("dailyAverageCoList", dailyAverageCoList);
            List<Map<String, Object>> dailyLpgAverageList = statisticsDataLpg.calculateDailyAverages(macAddress);
            model.addAttribute("dailyAverageLpgList", dailyLpgAverageList);
            List<Map<String, Object>> dailySmokeAverageList = statisticsDataSmoke.calculateDailyAverages(macAddress);
            model.addAttribute("dailyAverageSmokeList", dailySmokeAverageList);
            // Prepare radar chart data current week average for  CO, LPG, and Smoke
            List<Map<String, Object>> radarChartDataCoList = statisticsDataCoLevel.prepareRadarChartData(macAddress);
            model.addAttribute("radarChartDataCoList", radarChartDataCoList);
            List<Map<String, Object>> radarChartDataSmokeList = statisticsDataSmoke.prepareRadarChartData(macAddress);
            model.addAttribute("radarChartDataSmokeList", radarChartDataSmokeList);
            List<Map<String, Object>> radarChartDataLpgList = statisticsDataLpg.prepareRadarChartData(macAddress);
            model.addAttribute("radarChartDataLpgList", radarChartDataLpgList);
            // Prepare polar chart data previous week for ech day of CO, LPG, and Smoke
            List<Map<String, Object>> polarChartDataList = statisticsDataCoLevel.preparePolarChartData(macAddress);
            model.addAttribute("polarChartDataCoList", polarChartDataList);
            List<Map<String, Object>> polarChartDataLpg = statisticsDataLpg.preparePolarChartData(macAddress);
            model.addAttribute("polarChartDataLpgList", polarChartDataLpg);
            List<Map<String, Object>> polarChartDataSmokeList = statisticsDataSmoke.preparePolarChartData(macAddress);
            model.addAttribute("polarChartDataSmokeList", polarChartDataSmokeList);

            //Predicted data
            List<PredictedData> predictedDataList = predictedDataService.getPredictedDataByMacAddress(macAddress);
            model.addAttribute("predictedDataList", predictedDataList);
        } catch (Exception e) {
            logger.error("Error fetching data for MAC Address: {}", macAddress, e);
        }
        return "gasLeakReports";
    }
}
