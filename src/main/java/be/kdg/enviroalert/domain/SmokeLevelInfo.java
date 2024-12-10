package be.kdg.enviroalert.domain;

import java.time.LocalDateTime;

public class SmokeLevelInfo extends SensorData {

    private double smokeLevel;
    private LocalDateTime registeredTime;

    public SmokeLevelInfo(double smokeLevel, LocalDateTime registeredTime) {
        this.smokeLevel = smokeLevel;
        this.registeredTime = registeredTime;
    }

    public double getSmokeLevel() {
        return smokeLevel;
    }

    public LocalDateTime getRegisteredTime() {
        return registeredTime;
    }
}
