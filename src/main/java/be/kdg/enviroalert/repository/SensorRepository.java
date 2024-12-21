package be.kdg.enviroalert.repository;

import be.kdg.enviroalert.domain.Sensor;
import be.kdg.enviroalert.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SensorRepository extends JpaRepository<Sensor, Long> {
    List<Sensor> findByStatus(String status);
    Sensor findByMacAddress(String macAddress);
    List<Sensor> findAllByUser(User user);
    void deleteByMacAddress(String macAddress);
}

