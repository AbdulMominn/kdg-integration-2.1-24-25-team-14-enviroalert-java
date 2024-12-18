package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.Sensor;
import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.repository.SensorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SensorServiceImpl implements SensorService {

    private final SensorRepository sensorRepository;

    @Autowired
    public SensorServiceImpl(SensorRepository sensorRepository) {
        this.sensorRepository = sensorRepository;
    }

    @Override
    public void addSensor(Sensor sensor) {
        sensorRepository.save(sensor);
    }

    public List<Sensor> getSensorsByUser(User user) {
        return sensorRepository.findAllByUser(user);
    }


    @Override
    public void saveAll(List<Sensor> sensorList) {
        sensorRepository.saveAll(sensorList);
    }

    @Override
    public List<Sensor> getAllSensors() {
        return sensorRepository.findAll();
    }

    @Override
    public Sensor getSensorByMacAddress(String macAddress) {
        return sensorRepository.findByMacAddress(macAddress);
    }

    @Override
    public List<Sensor> getSensorsByStatus(String status) {
        return sensorRepository.findByStatus(status);
    }

    public void deleteSensorByMacAddress(String macAddress) {
        Sensor sensor = sensorRepository.findByMacAddress(macAddress);
        sensorRepository.delete(sensor);
    }

    public void updateSensor(Sensor sensor) {
        sensorRepository.save(sensor);
    }


}
