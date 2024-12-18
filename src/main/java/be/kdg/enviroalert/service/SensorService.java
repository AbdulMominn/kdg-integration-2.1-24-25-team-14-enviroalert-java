package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.Sensor;
import be.kdg.enviroalert.domain.User;

import java.util.List;

public interface SensorService {
    void addSensor(Sensor sensor);
    void saveAll(List<Sensor> sensorList);
    List<Sensor> getAllSensors();
    Sensor getSensorByMacAddress(String MacAddress);
    List<Sensor> getSensorsByStatus(String status);
    List<Sensor> getSensorsByUser(User user);
    void deleteSensorByMacAddress(String macAddress);
    void updateSensor(Sensor sensor);
}
