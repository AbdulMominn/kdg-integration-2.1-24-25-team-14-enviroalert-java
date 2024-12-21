package be.kdg.enviroalert.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "sensors")
public class Sensor {

    @Id
    @Size(max = 17, message = "The MAC address must not exceed 17 characters.")
    private String macAddress;
    private String name;

    @Enumerated(EnumType.STRING)
    private Status status;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "sensor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SensorData> sensorDataList = new ArrayList<>();

    public Sensor() {}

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

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<SensorData> getSensorData() {
        return sensorDataList;
    }

    public void setSensorData(List<SensorData> sensorDataList) {
        this.sensorDataList = sensorDataList;
    }

    public void addSensorData(SensorData sensorData) {
        sensorDataList.add(sensorData);
        sensorData.setSensor(this);
    }

    public void removeSensorData(SensorData sensorData) {
        sensorDataList.remove(sensorData);
        sensorData.setSensor(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sensor sensor = (Sensor) o;
        return Objects.equals(macAddress, sensor.macAddress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(macAddress);
    }

    @Override
    public String toString() {
        return "Sensor{" +
                "macAddress='" + macAddress + '\'' +
                ", name='" + name + '\'' +
                ", status=" + status +
                ", user=" + user +
                '}';
    }
}
