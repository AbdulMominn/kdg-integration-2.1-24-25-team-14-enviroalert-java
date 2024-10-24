package be.kdg.enviroalert.domain;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

@Entity
public class SensorData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ipAddress;
    private String macAddress;
    private float coLevel;
    private float smokeLevel;
    private float lpgLevel;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    public SensorData() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public float getCoLevel() {
        return coLevel;
    }

    public void setCoLevel(float coLevel) {
        this.coLevel = coLevel;
    }

    public float getSmokeLevel() {
        return smokeLevel;
    }

    public void setSmokeLevel(float smokeLevel) {
        this.smokeLevel = smokeLevel;
    }

    public float getLpgLevel() {
        return lpgLevel;
    }

    public void setLpgLevel(float lpgLevel) {
        this.lpgLevel = lpgLevel;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "SensorData{" +
                "id=" + id +
                ", ipAddress='" + ipAddress + '\'' +
                ", macAddress='" + macAddress + '\'' +
                ", coLevel=" + coLevel +
                ", smokeLevel=" + smokeLevel +
                ", lpgLevel=" + lpgLevel +
                ", timestamp=" + timestamp +
                '}';
    }
}
