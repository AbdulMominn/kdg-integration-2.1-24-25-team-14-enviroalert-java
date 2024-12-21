package be.kdg.enviroalert.presentation.controller;

import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.service.SensorDataService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/api/sensor-data")
public class SensorDataController {
    private static final Logger LOG = LoggerFactory.getLogger(SensorDataController.class);

    @Autowired
    private SensorDataService sensorDataService;

    @PostMapping("/data-single")
    public ResponseEntity<String> receiveSensorData(@RequestBody SensorData sensorData, HttpServletRequest request) {
        LOG.info("Receive sensor data");
        return receiveSensorData(List.of(sensorData), request);
    }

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
        //sensorDataService.saveAll(sensorDataList);

        return new ResponseEntity<>("Data received and saved successfully", HttpStatus.OK);
    }

    @GetMapping("/view/{macAddress}")
    public String viewSensorData(Model model, @PathVariable String macAddress) {
        LOG.info("Fetching sensor data...");
        List<SensorData> sensorDataList = sensorDataService.getSensorDataByMacAddress(macAddress);
        LOG.info("Fetched {} entries from the database.", sensorDataList.size());
        List<Double> sensorDataStatistics = sensorDataService.processSensorData(sensorDataList);
        model.addAttribute("sensorDataList", sensorDataList);
        model.addAttribute("sensorDataStatistics", sensorDataStatistics);
        return "sensor-data";
    }
}







