package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.PredictedData;
import be.kdg.enviroalert.domain.SensorData;

import java.util.List;

public interface PredictedDataService {

    List<PredictedData> getAllPredictedData();
    List<PredictedData> getPredictedDataByMacAddress(String macAddress);
    List<Double> processPredictedData(List<SensorData> sensorDataList);
}
