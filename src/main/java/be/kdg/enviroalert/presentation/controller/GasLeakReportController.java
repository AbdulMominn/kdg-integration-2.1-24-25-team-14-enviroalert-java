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

import java.util.List;
import java.util.Map;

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
            List<SensorData> sensorData = sensorDataService.getSensorDataByMacAddress(macAddress);
            Map<String, Object> coLevel = statisticsDataCoLevel.prepareData(macAddress);
            Map<String, Object> lpgLevel = statisticsDataLpg.prepareData(macAddress);
            Map<String, Object> smokeLevel = statisticsDataSmoke.prepareData(macAddress);
//            model.addAttribute("sensorData", sensorData);
//            model.addAttribute("coLevel", coLevel);
//            model.addAttribute("lpgLevel", lpgLevel);
//            model.addAttribute("smokeLevel", smokeLevel);
//            logger.info("Successfully fetched data for MAC Address: {}", macAddress);
//            logger.debug("CO Level Data: {}", coLevel);
//            logger.debug("LPG Level Data: {}", lpgLevel);
//            logger.debug("Smoke Level Data: {}", smokeLevel);
        } catch (Exception e) {
            logger.error("Error fetching data for MAC Address: {}", macAddress, e);
        }
        return "gasLeakReports";
    }
}

