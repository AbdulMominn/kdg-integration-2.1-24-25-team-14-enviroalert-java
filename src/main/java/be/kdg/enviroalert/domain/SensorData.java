package be.kdg.enviroalert.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class SensorData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ipAddress;
    private String macAddress;
    private double coLevel;
    private double smokeLevel;
    private double lpgLevel;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    @OneToOne(mappedBy = "sensorData")
    private WifiData wifiData;

    public SensorData() {}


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

    public double getCoLevel() {
        return coLevel;
    }

    public void setCoLevel(float coLevel) {
        this.coLevel = coLevel;
    }

    public double getSmokeLevel() {
        return smokeLevel;
    }

    public void setSmokeLevel(float smokeLevel) {
        this.smokeLevel = smokeLevel;
    }

    public double getLpgLevel() {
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

    public WifiData getWifiData() {
        return wifiData;
    }

    public void setWifiData(WifiData wifiData) {
        this.wifiData = wifiData;
    }

    @Override
    public String toString() {
        return "SensorData{" +
                "ipAddress='" + ipAddress + '\'' +
                ", macAddress='" + macAddress + '\'' +
                ", coLevel=" + coLevel +
                ", smokeLevel=" + smokeLevel +
                ", lpgLevel=" + lpgLevel +
                ", timestamp=" + timestamp +
                ", wifiData=" + wifiData +
                '}';
    }
}
