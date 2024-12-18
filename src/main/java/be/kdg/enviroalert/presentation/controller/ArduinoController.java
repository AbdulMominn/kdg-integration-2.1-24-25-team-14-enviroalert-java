//package be.kdg.enviroalert.presentation.controller;
//
//import be.kdg.enviroalert.domain.Sensor;
//import be.kdg.enviroalert.domain.Status;
//import be.kdg.enviroalert.domain.User;
//import be.kdg.enviroalert.repository.UserRepository;
//import be.kdg.enviroalert.service.SensorService;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import java.util.Optional;
//
//@Controller
//public class ArduinoController {
//    private final SensorService sensorService;
//    private final UserRepository userRepository;
//
//    Sensor sensor=new Sensor();
//
//    @GetMapping("/Home")
//    public String newArduino(Model model, @AuthenticationPrincipal UserDetails userDetails) {
//        String username=userDetails.getUsername();
//        User user=userRepository.findByUsername(username);
//        model.addAttribute("sensors", sensorService.getSensorsByUser(user));
//        return "MainPage";
//    }
//
//    public ArduinoController(SensorService sensorService, UserRepository userRepository) {
//        this.sensorService = sensorService;
//        this.userRepository = userRepository;
//    }
//
//    @PostMapping("/addArduino")
//    public String addArduino(@RequestParam("arduinoName") String arduinoName,
//                             @RequestParam("arduinoMacAddress") String arduinoMacAddress
//                             ) {
//
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
//        String username = userDetails.getUsername();
//        User user = userRepository.findByUsername(username);
//
//        Sensor sensor= new Sensor();
//        sensor.setName(arduinoName);
//        sensor.setMacAddress(arduinoMacAddress);
//        sensor.setStatus(Status.ACTIVE);
//        sensor.setUser(user);
//        System.out.println(sensor);
//        sensorService.addSensor(sensor);
//        System.out.println("Added Arduino: " + arduinoName + " with MAC " + arduinoMacAddress);
//        System.out.println("Current List: " + sensorService.getAllSensors());
//        return "redirect:/Home";
//    }
//
//}

//
package be.kdg.enviroalert.presentation.controller;

import be.kdg.enviroalert.domain.Sensor;
import be.kdg.enviroalert.domain.Status;
import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.repository.UserRepository;
import be.kdg.enviroalert.service.SensorService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ArduinoController {
    private final SensorService sensorService;
    private final UserRepository userRepository;

    Sensor sensor = new Sensor();


    public ArduinoController(SensorService sensorService, UserRepository userRepository) {
        this.sensorService = sensorService;
        this.userRepository = userRepository;
    }

    @GetMapping("/AddDevice")
    public String newArduino(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername();
        User user = userRepository.findByEmail(email);


        List<Sensor> userSensors = sensorService.getSensorsByUser(user);

        if (!userSensors.isEmpty()) {
            model.addAttribute("sensor", userSensors.getFirst()); // Display the first sensor
        }
        model.addAttribute("sensors", sensorService.getSensorsByUser(user));
        return "Add Device";
    }

    @PostMapping("/addArduino")
    public String addArduino(@RequestParam("arduinoName") String arduinoName,
                             @RequestParam("arduinoMacAddress") String arduinoMacAddress) {

        // Retrieve authenticated user's email
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String email = userDetails.getUsername();
        User user = userRepository.findByEmail(email);

        Sensor sensor = new Sensor();
        sensor.setName(arduinoName);
        sensor.setMacAddress(arduinoMacAddress);
        sensor.setStatus(Status.ACTIVE);
        sensor.setUser(user);

        sensorService.addSensor(sensor);

        System.out.println("Added Arduino: " + arduinoName + " with MAC " + arduinoMacAddress);
        System.out.println("Current List: " + sensorService.getAllSensors());

        return "redirect:/AddDevice";
    }

    @PostMapping("/deleteSensor")
    public String deleteSensor(@RequestParam("macAddress") String macAddress) {
        sensorService.deleteSensorByMacAddress(macAddress);
        System.out.println("Deleted sensor with MAC Address: " + macAddress);
        return "redirect:/AddDevice";
    }



    @PostMapping("/editSensor")
    public String editSensor(@RequestParam("OriginalMacAddress") String originalMacAddress,
                             @RequestParam("name") String name,
                             @RequestParam("newMacAddress") String newMacAddress) {
        Sensor sensor = sensorService.getSensorByMacAddress(originalMacAddress);
        if (sensor != null) {
            sensor.setName(name);
            sensor.setMacAddress(newMacAddress);
            sensorService.updateSensor(sensor);
        }
        return "redirect:/AddDevice";
    }

}