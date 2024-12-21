package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.Alert;
import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.repository.AlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertService {

    // Threshold values for detecting hazardous levels
    private  final double CO_THRESHOLD = 20.0;      // Example thresholds
    private  final double SMOKE_THRESHOLD = 22.0;
    private  final double LPG_THRESHOLD = 18.0;
    private static final Logger logger = LoggerFactory.getLogger(AlertService.class);

    private final AlertRepository alertRepository;
    private final MailService mailService;

    public AlertService(AlertRepository alertRepository, MailService mailService) {
        this.alertRepository = alertRepository;
        this.mailService = mailService;
        logger.debug("AlertService initialized.");
    }


    /**
     * Generates an alert for a specific user based on sensor data and a message.
     */
    public void generateAlert(String message, SensorData sensorData, User user) {
        logger.debug("Generating alert for user: {}, message: {}", user.getUsername(), message);

        // Create a new Alert object and associate it with the device and user
        Alert alert = new Alert(message, LocalDateTime.now(), sensorData, user);

        // Save the alert in the database
        alertRepository.save(alert);
        logger.info("Alert saved for user: {}", user.getUsername());

        // Send email notification
        sendAlertEmail(user, message, sensorData);
    }

    /**
     * Sends an alert email to the user.
     */
    private void sendAlertEmail(User user, String message, SensorData sensorData) {
        try {
            logger.debug("Preparing to send alert email to user: {}", user.getUsername());

            String subject = "EnviroAlert: Threshold Breach Detected";
            String emailBody = buildEmailBody(user, message, sensorData);

            mailService.sendEmail(
                    user.getEmail(),
                    subject,
                    emailBody
            );

            logger.info("Alert email sent to user: {}", user.getUsername());
        } catch (Exception e) {
            logger.error("Failed to send alert email to user: {}", user.getUsername(), e);
        }
    }

    /**
     * Builds the email body for alert notifications.
     */
    private String buildEmailBody(User user, String message, SensorData sensorData) {
        logger.debug("Building email body for user: {}, message: {}", user.getUsername(), message);

        String sensorName = sensorData.getSensor().getName();
        StringBuilder gasDetails = new StringBuilder();

        // Add specific gas details based on the message
        if (message.contains("Carbon Monoxide")) {
            gasDetails.append(String.format("<li>Current CO Level: %.2f</li>", sensorData.getCoLevel()));
        }
        if (message.contains("Smoke")) {
            gasDetails.append(String.format("<li>Current Smoke Level: %.2f</li>", sensorData.getSmokeLevel()));
        }
        if (message.contains("LPG")) {
            gasDetails.append(String.format("<li>Current LPG Level: %.2f</li>", sensorData.getLpgLevel()));
        }

        return String.format(
                "<html>" +
                        "<body>" +
                        "<h2>Important Safety Alert</h2>" +
                        "<p>Dear %s,</p>" +
                        "<p>We have detected the following safety threshold exceedances in your <strong>%s</strong> sensor (MAC: %s):</p>" +
                        "<h3>Specific Details:</h3>" +
                        "<ul>" +
                        "%s" + // This is replaced with gasDetails.toString()
                        "</ul>" +
                        "<p>Please take immediate precautions to ensure your safety.</p>" +
                        "<p>Stay safe,<br>EnviroAlert Team</p>" +
                        "</body>" +
                        "</html>",
                user.getUsername(),                     // Replaces the first %s
                sensorName,
                sensorData.getSensor().getMacAddress(),
                gasDetails.toString()

        );
    }


    // Helper method to determine which gas exceeded the threshold
    /**
     * Determines which gases exceed the threshold and generates an alert.
     */

    public boolean determineExceedingGas(User user, SensorData sensorData) {
        StringBuilder alertMessage = new StringBuilder();
        boolean alertGenerated = false;

        // Check for threshold exceeds and append to alertMessage

        if (sensorData.getCoLevel() > CO_THRESHOLD) {
            alertMessage.append("Carbon Monoxide (CO) threshold exceeded.\n");
            logger.warn("CO threshold exceeded for user: {}, level: {}", user.getUsername(), sensorData.getCoLevel());
            alertGenerated = true;
        }
        if (sensorData.getSmokeLevel() > SMOKE_THRESHOLD) {
            alertMessage.append("Smoke threshold exceeded.\n");
            logger.warn("Smoke threshold exceeded for user: {}, level: {}", user.getUsername(), sensorData.getSmokeLevel());
            alertGenerated = true;
        }
        if (sensorData.getLpgLevel() > LPG_THRESHOLD) {
            alertMessage.append("LPG threshold exceeded.\n");
            logger.warn("LPG threshold exceeded for user: {}, level: {}", user.getUsername(), sensorData.getLpgLevel());
            alertGenerated = true;
        }

        // If any alert is generated, send a consolidated notification
        if (alertGenerated) {
            generateAlert(alertMessage.toString(), sensorData, user);
        }

        return alertGenerated;
    }

    // Helper method to get the level of the exceeding gas
    private double getGasLevel(SensorData sensorData, String message) {
        if (message.contains("Carbon Monoxide (CO)")) {
            return sensorData.getCoLevel();
        } else if (message.contains("Smoke")) {
            return sensorData.getSmokeLevel();
        } else if (message.contains("LPG")) {
            return sensorData.getLpgLevel();
        } else {
            logger.warn("Unknown gas type in message: {}", message);
            return 0.0;
        }
    }

    /**
     * Retrieves all alerts for a specific user.
     */
    public List<Alert> getAlertsForUser(User user) {
        return alertRepository.findByUser(user);
    }

    /**
     * Clears all alerts for a specific user.
     */
    public void clearAlertsForUser(User user) {
        alertRepository.deleteByUser(user);
    }

    // Threshold getters for external use
    public double getCO_THRESHOLD() {
        return CO_THRESHOLD;
    }

    public double getSMOKE_THRESHOLD() {
        return SMOKE_THRESHOLD;
    }

    public double getLPG_THRESHOLD() {
        return LPG_THRESHOLD;
    }
}
