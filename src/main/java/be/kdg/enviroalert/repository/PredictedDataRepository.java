package be.kdg.enviroalert.repository;

import be.kdg.enviroalert.domain.PredictedData;
import be.kdg.enviroalert.domain.SensorData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PredictedDataRepository extends JpaRepository<PredictedData, Long> {
    List<PredictedData> findAllByOrderByTimestampDesc();

    List<PredictedData> findAllBySensor_MacAddress(String macAddress);
}
