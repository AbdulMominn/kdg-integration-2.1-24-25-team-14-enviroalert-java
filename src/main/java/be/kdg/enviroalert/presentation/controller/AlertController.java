package be.kdg.enviroalert.presentation.controller;


import be.kdg.enviroalert.domain.Alert;
import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.service.AlertService;
import be.kdg.enviroalert.service.MailService;
import be.kdg.enviroalert.service.SensorDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private static final Logger logger = LoggerFactory.getLogger(AlertController.class);

    // Dependencies injected via constructor
    private  AlertService alertService;
    private  SensorDataService sensorDataService;
    private  SimpMessagingTemplate messagingTemplate;
    private User user;

    private MailService mailService;

    public AlertController(AlertService alertService,
                           SensorDataService sensorDataService,
                           SimpMessagingTemplate messagingTemplate,
                           MailService mailService) {
        this.alertService = alertService;
        this.sensorDataService = sensorDataService;
        this.messagingTemplate = messagingTemplate;
        this.mailService = mailService;
    }


    /**
     * Generates alerts based on sensor data exceeding thresholds for specified MAC addresses.
     *
     * @param message      The alert message.
     * @param macAddresses List of MAC addresses to check.
     */

    @PostMapping("/generate")
    public void generateAlert(
            @RequestParam String message,
            @RequestParam List<String> macAddresses
    ) {
        logger.info("Received request to generate alerts with message '{}' for MAC addresses: {}", message, macAddresses);


        // Retrieve sensor data for the provided MAC addresses
        List<List<SensorData>> allSensorData = sensorDataService.getSensorDataForMultipleMacAddresses(macAddresses);

        if (allSensorData.isEmpty()) {
            logger.warn("No sensor data found for the provided MAC addresses: {}", macAddresses);
            throw new IllegalArgumentException("No sensor data found for the provided MAC addresses.");
        }

        // Process each sensor data record
        for (List<SensorData> sensorDataList : allSensorData) {
            for (SensorData sensorData : sensorDataList) {
                if (alertService.determineExceedingGas(user, sensorData)) {
                    // Generate alert
                    alertService.generateAlert(message, sensorData, user);

                    // Send WebSocket message
                    sendAlertNotification(user, message, sensorData);

                    logger.info("Alert generated for SensorData ID: {}, MAC Address: {}",
                            sensorData.getId(), sensorData.getSensor().getMacAddress());
                } else {
                    logger.debug("No threshold breach for SensorData ID: {}, MAC Address: {}",
                            sensorData.getId(), sensorData.getSensor().getMacAddress());
                }
            }
        }

        logger.info("Finished processing alert generation for MAC addresses: {}", macAddresses);
    }


    /**
     * Sends a WebSocket notification to the user when an alert is generated.
     *
     * @param user      The user receiving the notification.
     * @param message   The alert message.
     * @param sensorData The sensor data that triggered the alert.
     */
    private void sendAlertNotification(User user, String message, SensorData sensorData) {
       logger.debug("Preparing alert");
        // Prepare alert notification payload
        AlertNotification notification = new AlertNotification(
                message,
                sensorData.getSensor().getMacAddress(),
                sensorData.getCoLevel(),
                sensorData.getSmokeLevel(),
                sensorData.getLpgLevel()
        );

        // Send to user-specific queue
        messagingTemplate.convertAndSendToUser(
                user.getUsername(),
                "/queue/alerts",
                notification
        );
        logger.debug("Alert notification sent for SensorData ID: {}", sensorData.getId());
    }


    // Inner class for WebSocket message payload
    public static class AlertNotification {
        private String message;
        private String sensorMacAddress;
        private double coLevel;
        private double smokeLevel;
        private double lpgLevel;

        // Constructor
        public AlertNotification(String message, String sensorMacAddress,
                                 double coLevel, double smokeLevel, double lpgLevel) {
            this.message = message;
            this.sensorMacAddress = sensorMacAddress;
            this.coLevel = coLevel;
            this.smokeLevel = smokeLevel;
            this.lpgLevel = lpgLevel;
        }

        // Getters (required for JSON serialization)
        public String getMessage() { return message; }
        public String getSensorMacAddress() { return sensorMacAddress; }
        public double getCoLevel() { return coLevel; }
        public double getSmokeLevel() { return smokeLevel; }
        public double getLpgLevel() { return lpgLevel; }
    }


    /**
     * Retrieves all alerts associated with the authenticated user.
     *
     * @param user The authenticated user.
     * @return List of alerts for the user.
     */

    @GetMapping
    public List<Alert> getAlerts(@AuthenticationPrincipal User user) {
        return alertService.getAlertsForUser(user);
    }


    /**
     * Sends a test email to verify the mail service.
     *
     * @param to Recipient email address.
     * @return Response indicating success.
     */

    @PostMapping("/test-email")
     public ResponseEntity<String> sentTestEmail(@RequestParam String to){
         mailService.sendTest( to,"test mail","Just testing ignore for now ");
         return  new ResponseEntity<>( "Email sent successfully", HttpStatus.OK);
        }

    }

