package be.kdg.enviroalert.domain;

import java.time.LocalDateTime;

public class LpgLevelInfo extends SensorData {

    private double lpgLevel;
    private LocalDateTime registeredTime;

    public LpgLevelInfo(double lpgLevel, LocalDateTime registeredTime) {
        this.lpgLevel = lpgLevel;
        this.registeredTime = registeredTime;
    }

    public double getLpgLevel() {
        return lpgLevel;
    }

    public LocalDateTime getRegisteredTime() {
        return registeredTime;
    }
}

