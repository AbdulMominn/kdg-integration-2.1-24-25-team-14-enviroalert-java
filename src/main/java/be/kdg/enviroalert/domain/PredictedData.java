package be.kdg.enviroalert.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_predictions")
public class PredictedData {
    @Id
    private Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    @ManyToOne
    @JoinColumn(name = "mac_address", referencedColumnName = "macAddress")
    private Sensor sensor;

    private double co_level;
    private double smoke_level;
    private double lpg_level;
    private String username;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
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

    public double getCo_level() {
        return co_level;
    }

    public void setCo_level(double co_level) {
        this.co_level = co_level;
    }

    public double getSmoke_level() {
        return smoke_level;
    }

    public void setSmoke_level(double smoke_level) {
        this.smoke_level = smoke_level;
    }

    public double getLpg_level() {
        return lpg_level;
    }

    public void setLpg_level(double lpg_level) {
        this.lpg_level = lpg_level;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
