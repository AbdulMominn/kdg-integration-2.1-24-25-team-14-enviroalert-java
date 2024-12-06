package be.kdg.enviroalert.presentation.controller;

import be.kdg.enviroalert.domain.Sensor;
import be.kdg.enviroalert.domain.Status;
import be.kdg.enviroalert.service.SensorService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ArduinoController {
    private final SensorService sensorService;

    Sensor sensor=new Sensor();

    public ArduinoController(SensorService sensorService) {
        this.sensorService = sensorService;
    }

    @PostMapping("/addArduino")
    public String addArduino(@RequestParam("arduinoName") String arduinoName,
                             @RequestParam("arduinoMacAddress") String arduinoMacAddress) {
        Sensor sensor=new Sensor();
        sensor.setName(arduinoName);
        sensor.setMacAddress(arduinoMacAddress);
        sensor.setStatus(Status.ACTIVE);
        sensorService.addSensor(sensor);
        System.out.println("Added Arduino: " + arduinoName + " with MAC " + arduinoMacAddress);
        System.out.println("Current List: " + sensorService.getAllSensors());
        return "redirect:/Home";
    }
}
