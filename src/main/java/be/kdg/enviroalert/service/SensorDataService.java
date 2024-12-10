package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.SensorData;

import java.util.List;


public interface SensorDataService {

    void saveAll(List<SensorData> sensorDataList);
    List<SensorData> getAllSensorData();
    List<SensorData> getSensorDataByMacAddress(String macAddress);
    List<Double> processSensorData(List<SensorData> sensorDataList);
}
