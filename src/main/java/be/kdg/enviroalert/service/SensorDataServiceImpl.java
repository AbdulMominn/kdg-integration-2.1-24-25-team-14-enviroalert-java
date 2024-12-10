package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.SensorData;
import be.kdg.enviroalert.adapter.EventAdapter;
import be.kdg.enviroalert.adapter.RawEvent;
import be.kdg.enviroalert.designpattern.compositepattern.CompositeProcessor;
import be.kdg.enviroalert.designpattern.factorypattern.ProcessorFactory;
import be.kdg.enviroalert.designpattern.strategypattern.DataEvent;
import be.kdg.enviroalert.repository.SensorDataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SensorDataServiceImpl implements SensorDataService {
    private static final Logger logger = LoggerFactory.getLogger(SensorDataService.class);

    @Autowired
    private SensorDataRepository sensorDataRepository;

    @Autowired
    private ProcessorFactory processorFactory;

    @Autowired
    private EventAdapter eventAdapter;

    @Override
    public void saveAll(List<SensorData> sensorDataList) {
        sensorDataRepository.saveAll(sensorDataList);
    }

    @Override
    public List<SensorData> getAllSensorData() {
        return sensorDataRepository.findAllByOrderByTimestampDesc();
    }

    @Override
    public List<SensorData> getSensorDataByMacAddress(String macAddress) {
        List<SensorData> sensorData = sensorDataRepository.findAllBySensor_MacAddress(macAddress);
        logger.info("Sensor Data List length: {}", sensorData.size());
        return sensorData;
    }

    @Override
    public List<Double> processSensorData(List<SensorData> sensorDataList) {
        List<Double> statistics = computeStatistics(sensorDataList);
        triggerEventProcessing(statistics);
        return statistics;
    }

    private List<Double> computeStatistics(List<SensorData> sensorDataList) {
        logger.debug("Calculating sums for CO, Smoke, and LPG levels.");
        double sumCO = sensorDataList.stream().mapToDouble(SensorData::getCoLevel).sum();
        double sumSmoke = sensorDataList.stream().mapToDouble(SensorData::getSmokeLevel).sum();
        double sumLPG = sensorDataList.stream().mapToDouble(SensorData::getLpgLevel).sum();
        logger.debug("Calculating averages for CO, Smoke, and LPG levels.");
        double averageCO = sensorDataList.stream().mapToDouble(SensorData::getCoLevel).average().orElse(0.0);
        double averageSmoke = sensorDataList.stream().mapToDouble(SensorData::getSmokeLevel).average().orElse(0.0);
        double averageLPG = sensorDataList.stream().mapToDouble(SensorData::getLpgLevel).average().orElse(0.0);
        logger.debug("Calculating max values for CO, Smoke, and LPG levels.");
        double maxCO = sensorDataList.stream().mapToDouble(SensorData::getCoLevel).max().orElse(0.0);
        double maxSmoke = sensorDataList.stream().mapToDouble(SensorData::getSmokeLevel).max().orElse(0.0);
        double maxLPG = sensorDataList.stream().mapToDouble(SensorData::getLpgLevel).max().orElse(0.0);
        logger.debug("Calculating min values for CO, Smoke, and LPG levels.");
        double minCO = sensorDataList.stream().mapToDouble(SensorData::getCoLevel).min().orElse(0.0);
        double minSmoke = sensorDataList.stream().mapToDouble(SensorData::getSmokeLevel).min().orElse(0.0);
        double minLPG = sensorDataList.stream().mapToDouble(SensorData::getLpgLevel).min().orElse(0.0);
        logger.info("Statistics calculated successfully.");
        return List.of(sumCO, sumSmoke, sumLPG, averageCO, averageSmoke, averageLPG, maxCO, maxSmoke, maxLPG, minCO, minSmoke, minLPG);
    }

    private void triggerEventProcessing(List<Double> statistics) {
        logger.info("Triggering event processing with the calculated statistics.");
        processEvent("SUM", statistics.subList(0, 3));
        processEvent("AVERAGE", statistics.subList(3, 6));
        processEvent("MAX", statistics.subList(6, 9));
        processEvent("MIN", statistics.subList(9, 12));
        logger.info("Event processing completed.");
    }

    private void processEvent(String eventType, List<Double> data) {
        List<Integer> intValues = data.stream().map(Double::intValue).toList();
        RawEvent rawEvent = new RawEvent(eventType, intValues);
        DataEvent dataEvent = eventAdapter.adapt(rawEvent);
        CompositeProcessor compositeProcessor = new CompositeProcessor();
        compositeProcessor.addProcessor(processorFactory.createProcessor(eventType));
        logger.debug("Processing {} event.", eventType);
        compositeProcessor.
                process(dataEvent);
    }
}
