package be.kdg.enviroalert.presentation.viewmodel;

import java.time.LocalDateTime;

public class SensorDTO {
    private String macAddress;
    private String name;
    private String status;
    private LocalDateTime firstReadingTimestamp;

    // Getters and setters

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getFirstReadingTimestamp() {
        return firstReadingTimestamp;
    }

    public void setFirstReadingTimestamp(LocalDateTime firstReadingTimestamp) {
        this.firstReadingTimestamp = firstReadingTimestamp;
    }
}

