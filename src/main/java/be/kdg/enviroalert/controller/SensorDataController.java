package be.kdg.enviroalert.controller;

import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.service.SensorDataService;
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

    @Autowired
    private SensorDataService sensorDataService;

    @PostMapping("/data")
    public ResponseEntity<String> receiveSensorData(@RequestBody SensorData sensorData) {
        sensorDataService.save(sensorData);
        return new ResponseEntity<>("Data received and saved successfully", HttpStatus.OK);
    }

    @GetMapping("/view")
    public String viewSensorData(Model model) {
        List<SensorData> sensorDataList = sensorDataService.getAllSensorData();
        model.addAttribute("sensorDataList", sensorDataList);
        return "sensor-data";
    }
}
