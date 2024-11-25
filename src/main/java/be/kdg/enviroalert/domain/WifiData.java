package be.kdg.enviroalert.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class WifiData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String location;
    private String ipAddress;

    @ManyToOne
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    @OneToOne
    @JoinColumn(name = "sensordata_id", nullable = false)
    private SensorData sensorData;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime time;

    // Default constructor
    public WifiData() {}

    // Constructor with additional parameters
    public WifiData(String location, String ipAddress, LocalDateTime time, Building building, SensorData sensorData) {
        this.location = location;
        this.ipAddress = ipAddress;
        this.time = time;
        this.building = building;
        this.sensorData = sensorData;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public Building getBuilding() {
        return building;
    }

    public void setBuilding(Building building) {
        this.building = building;
    }

    public SensorData getSensorData() {
        return sensorData;
    }

    public void setSensorData(SensorData sensorData) {
        this.sensorData = sensorData;
    }

    @Override
    public String toString() {
        return "WifiData{" +
                "id=" + id +
                ", location='" + location + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", buildingId=" + (building != null ? building.getId() : null) +
                ", sensorDataId=" + (sensorData != null ? sensorData.getId() : null) +
                ", time=" + time +
                '}';
    }
}
