package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.Sensor;
import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.presentation.viewmodel.SensorDTO;
import be.kdg.enviroalert.repository.SensorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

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
    @Transactional
    public List<SensorDTO> getSensorDTOsByUser(User user) {
        List<Sensor> sensors = sensorRepository.findAllByUser(user);
        return sensors.stream()
                .map(sensor -> {
                    SensorDTO dto = new SensorDTO();
                    dto.setMacAddress(sensor.getMacAddress());
                    dto.setName(sensor.getName());
                    dto.setStatus(sensor.getStatus().name());

                    // Find the first reading timestamp
                    sensor.getSensorData().stream()
                            .map(SensorData::getTimestamp)
                            .min(LocalDateTime::compareTo)
                            .ifPresent(dto::setFirstReadingTimestamp);

                    return dto;
                })
                .collect(Collectors.toList());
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
