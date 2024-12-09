package be.kdg.enviroalert.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "sensor_data")
public class SensorData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sensor_data_id;

    private String ipAddress;

    private double coLevel;
    private double smokeLevel;
    private double lpgLevel;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    @ManyToOne
    @JoinColumn(name = "mac_address", referencedColumnName = "mac_address")
    private Sensor sensor;

    public SensorData() {
    }

    public Long getId() {
        return sensor_data_id;
    }

    public void setId(Long id) {
        this.sensor_data_id = id;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public double getCoLevel() {
        return coLevel;
    }

    public void setCoLevel(double coLevel) {
        this.coLevel = coLevel;
    }

    public double getSmokeLevel() {
        return smokeLevel;
    }

    public void setSmokeLevel(double smokeLevel) {
        this.smokeLevel = smokeLevel;
    }

    public double getLpgLevel() {
        return lpgLevel;
    }

    public void setLpgLevel(double lpgLevel) {
        this.lpgLevel = lpgLevel;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Sensor getSensor() {
        return sensor;
    }

    public void setSensor(Sensor sensor) {
        this.sensor = sensor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SensorData that = (SensorData) o;
        return Objects.equals(sensor_data_id, that.sensor_data_id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(sensor_data_id);
    }

    @Override
    public String toString() {
        return "SensorData{" +
                "id=" + sensor_data_id +
                ", ipAddress='" + ipAddress + '\'' +
                ", coLevel=" + coLevel +
                ", smokeLevel=" + smokeLevel +
                ", lpgLevel=" + lpgLevel +
                ", timestamp=" + timestamp +
                '}';
    }
}
