package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.repository.SensorDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SensorDataService {

    @Autowired
    private SensorDataRepository sensorDataRepository;

    public void saveAll(List<SensorData> sensorDataList) {
        sensorDataRepository.saveAll(sensorDataList);
    }

    public List<SensorData> getAllSensorData() {
        return sensorDataRepository.findAllByOrderByTimestampDesc();
    }
}
