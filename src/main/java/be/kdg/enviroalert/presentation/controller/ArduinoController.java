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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Controller
public class ArduinoController {

    private static final Logger logger = LoggerFactory.getLogger(ArduinoController.class);

    private final SensorService sensorService;
    private final UserRepository userRepository;

    Sensor sensor = new Sensor();


    public ArduinoController(SensorService sensorService, UserRepository userRepository) {
        this.sensorService = sensorService;
        this.userRepository = userRepository;
    }

    /**
     * Handles the GET request to display the Add Device page.
     * Retrieves the authenticated user's sensors and displays the first sensor if available.
     *
     * @param model       Model to pass attributes to the view.
     * @param userDetails Authenticated user's details.
     * @return View name for the Add Device page.
     */

    @GetMapping("/AddDevice")
    public String newArduino(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        String email = userDetails.getUsername();
        User user = userRepository.findByEmail(email);
        logger.debug("Fetching sensors for user: {}", email);


        List<Sensor> userSensors = sensorService.getSensorsByUser(user);

        if (!userSensors.isEmpty()) {
            model.addAttribute("sensor", userSensors.getFirst()); // Display the first sensor
        }
        model.addAttribute("sensors", sensorService.getSensorsByUser(user));
        return "Add Device";
    }

    /**
     * Handles the POST request to add a new Arduino device.
     * Creates a new sensor and associates it with the authenticated user.
     *
     * @param arduinoName       Name of the Arduino device.
     * @param arduinoMacAddress MAC address of the Arduino device.
     * @return Redirect to the Add Device page.
     */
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

    /**
     * Handles the POST request to delete a sensor by its MAC address.
     *
     * @param macAddress MAC address of the sensor to delete.
     * @return Redirect to the Add Device page.
     */
    @PostMapping("/deleteSensor")
    public String deleteSensor(@RequestParam("macAddress") String macAddress) {
        sensorService.deleteSensorByMacAddress(macAddress);
        System.out.println("Deleted sensor with MAC Address: " + macAddress);
        return "redirect:/AddDevice";
    }

    /**
     * Handles the POST request to edit a sensor's details.
     * Updates the sensor's name and MAC address if it exists.
     *
     * @param originalMacAddress Original MAC address of the sensor.
     * @param name               New name for the sensor.
     * @param newMacAddress      New MAC address for the sensor.
     * @return Redirect to the Add Device page.
     */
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