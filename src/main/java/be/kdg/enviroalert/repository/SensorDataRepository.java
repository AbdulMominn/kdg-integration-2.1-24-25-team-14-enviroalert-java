package be.kdg.enviroalert.repository;

import be.kdg.enviroalert.domain.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SensorDataRepository extends JpaRepository<SensorData, Long> {
    List<SensorData> findAllByOrderByTimestampDesc();

    // Query to retrieve all sensor data by a particular mac address
    List<SensorData> findAllBySensor_MacAddress(String macAddress);
}
