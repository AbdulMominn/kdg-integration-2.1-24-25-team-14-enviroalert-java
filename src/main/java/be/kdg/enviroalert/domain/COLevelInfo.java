package be.kdg.enviroalert.domain;

import java.time.LocalDateTime;

public class COLevelInfo extends SensorData {

    private double coLevel;
    private LocalDateTime registeredTime;

    public COLevelInfo(double coLevel, LocalDateTime registeredTime) {
        this.coLevel = coLevel;
        this.registeredTime = registeredTime;
    }

    public double getCOLevel() {
        return coLevel;
    }

    public LocalDateTime getRegisteredTime() {
        return registeredTime;
    }
}
