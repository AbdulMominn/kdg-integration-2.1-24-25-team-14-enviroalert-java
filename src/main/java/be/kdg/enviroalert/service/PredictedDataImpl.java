package be.kdg.enviroalert.service;

import be.kdg.enviroalert.adapter.EventAdapter;
import be.kdg.enviroalert.designpattern.factorypattern.ProcessorFactory;
import be.kdg.enviroalert.domain.PredictedData;
import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.repository.PredictedDataRepository;
import be.kdg.enviroalert.repository.SensorDataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PredictedDataImpl implements PredictedDataService{
    private static final Logger logger = LoggerFactory.getLogger(SensorDataService.class);

    private PredictedDataRepository predictedDataRepository;

    private ProcessorFactory processorFactory;

    private EventAdapter eventAdapter;

    @Autowired
    public PredictedDataImpl(PredictedDataRepository predictedDataRepository, ProcessorFactory processorFactory, EventAdapter eventAdapter) {
        this.predictedDataRepository = predictedDataRepository;
        this.processorFactory = processorFactory;
        this.eventAdapter = eventAdapter;
    }

    @Override
    public List<PredictedData> getAllPredictedData() {
        return predictedDataRepository.findAllByOrderByTimestampDesc();
    }

    @Override
    public List<PredictedData> getPredictedDataByMacAddress(String macAddress) {
        List<PredictedData> predictedData = predictedDataRepository.findAllBySensor_MacAddress(macAddress);
//        logger.debug("Predicted Data List: {}", sensorData);
        return predictedData;
    }

    @Override
    public List<Double> processPredictedData(List<SensorData> sensorDataList) {
        return null;
    }
}
