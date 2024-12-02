package be.kdg.enviroalert.repository;

import be.kdg.enviroalert.domain.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SensorRepository extends JpaRepository<Sensor, Long> {
    List<Sensor> findByStatus(String status);
    Sensor findByMacAddress(String macAddress);
}

