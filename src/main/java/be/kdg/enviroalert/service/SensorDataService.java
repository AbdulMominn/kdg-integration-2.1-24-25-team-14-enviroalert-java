package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.repository.SensorDataRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;


import java.util.List;


public interface SensorDataService {


    void saveAll(List<SensorData> sensorDataList);
    List<SensorData> getAllSensorData();
    List<SensorData> getSensorDataByMacAddress(String macAddress);
    List<Double> processSensorData(List<SensorData> sensorDataList);

    List<SensorData> getTopSensorDataByMacAddress(String macAddress, int limit);

    List<List<SensorData>> getSensorDataForMultipleMacAddresses(List<String> macAddresses);
}
