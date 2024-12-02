package be.kdg.enviroalert.controller;

import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.service.SensorDataService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/api/sensor-data")
public class SensorDataController {
    private static final Logger LOG = LoggerFactory.getLogger(SensorDataController.class);

    @Autowired
    private SensorDataService sensorDataService;

    @PostMapping("/data")
    public ResponseEntity<String> receiveSensorData(@RequestBody List<SensorData> sensorDataList, HttpServletRequest request) {
        LOG.info("Receive sensor data");
        String ipAddress = request.getRemoteAddr();

        // Set the IP address for each sensor data
        for (SensorData sensorData : sensorDataList) {
            sensorData.setIpAddress(ipAddress);
        }

        // Process and save the data
        sensorDataService.processSensorData(sensorDataList);
        sensorDataService.saveAll(sensorDataList);

        return new ResponseEntity<>("Data received and saved successfully", HttpStatus.OK);
    }

    @GetMapping("/view")
    public String viewSensorData(Model model) {
        List<SensorData> sensorDataList = sensorDataService.getAllSensorData();
        List<Double> sensorDataStatistics = sensorDataService.processSensorData(sensorDataList);
        model.addAttribute("sensorDataList", sensorDataList);
        model.addAttribute("sensorDataStatistics", sensorDataStatistics);
        return "sensor-data";
    }

    @GetMapping("/contact")
    public String showContactPage() {
        return "contact";
    }

    @GetMapping("/FAQ")
    public String showFaqPage() {
        return "FAQ";
    }

    @GetMapping("/GasLeakReports")
    public String showReportsPage() {
        return "gasLeakReports";
    }

    @GetMapping("/Guide")
    public String showGuidePage() {
        return "guide";
    }

    @GetMapping("/Index")
    public String showIndexPage() {
        return "index";
    }

    @GetMapping("/Home")
    public String showHomePage() {
        return "MainPage";
    }

    @GetMapping("/team")
    public String showTeamPage() {
        return "team";
    }
}
