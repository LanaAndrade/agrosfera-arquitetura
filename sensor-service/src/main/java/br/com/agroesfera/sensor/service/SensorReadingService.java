package br.com.agroesfera.sensor.service;

import br.com.agroesfera.sensor.dto.SensorReadingDTO;
import br.com.agroesfera.sensor.exception.ResourceNotFoundException;
import br.com.agroesfera.sensor.model.SensorReading;
import br.com.agroesfera.sensor.model.SensorReading.SensorStatus;
import br.com.agroesfera.sensor.repository.SensorReadingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SensorReadingService {

    private static final Logger log = LoggerFactory.getLogger(SensorReadingService.class);

    private final SensorReadingRepository repository;
    private final RestTemplate            restTemplate;

    @Value("${alert.service.url}")
    private String alertServiceUrl;

    public SensorReadingService(SensorReadingRepository repository, RestTemplate restTemplate) {
        this.repository    = repository;
        this.restTemplate  = restTemplate;
    }

    public SensorReadingDTO.Response save(SensorReadingDTO.Request request) {
        SensorReading reading = new SensorReading();
        reading.setSensorId(request.getSensorId());
        reading.setLocation(request.getLocation());
        reading.setTemperature(request.getTemperature());
        reading.setHumidity(request.getHumidity());
        reading.setSoilMoisture(request.getSoilMoisture());
        reading.setLuminosity(request.getLuminosity());
        reading.setAirQualityIndex(request.getAirQualityIndex());
        reading.evaluateStatus();

        SensorReading saved = repository.save(reading);
        log.info("[SENSOR] Leitura registrada | sensor={} location={} status={}",
                saved.getSensorId(), saved.getLocation(), saved.getStatus());

        if (saved.getStatus() != SensorStatus.NORMAL) {
            notifyAlertService(saved);
        }
        return SensorReadingDTO.Response.from(saved);
    }

    public SensorReadingDTO.Response findById(Long id) {
        SensorReading r = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leitura nao encontrada com id: " + id));
        return SensorReadingDTO.Response.from(r);
    }

    public List<SensorReadingDTO.Response> findAll() {
        return repository.findAll().stream().map(SensorReadingDTO.Response::from).toList();
    }

    public List<SensorReadingDTO.Response> findBySensorId(String sensorId) {
        return repository.findBySensorIdOrderByRecordedAtDesc(sensorId)
                .stream().map(SensorReadingDTO.Response::from).toList();
    }

    public List<SensorReadingDTO.Response> findAnomalies() {
        return repository.findAnomalies().stream().map(SensorReadingDTO.Response::from).toList();
    }

    public List<SensorReadingDTO.Response> findByDateRange(LocalDateTime start, LocalDateTime end) {
        return repository.findByRecordedAtBetweenOrderByRecordedAtDesc(start, end)
                .stream().map(SensorReadingDTO.Response::from).toList();
    }

    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Leitura nao encontrada com id: " + id);
        }
        repository.deleteById(id);
        log.info("[SENSOR] Leitura removida | id={}", id);
    }

    private void notifyAlertService(SensorReading reading) {
        try {
            AlertPayload payload = new AlertPayload(
                    reading.getSensorId(), reading.getLocation(),
                    reading.getStatus().name(), reading.getTemperature(),
                    reading.getHumidity(), reading.getSoilMoisture());
            restTemplate.postForEntity(alertServiceUrl + "/api/v1/alerts/internal", payload, Void.class);
            log.info("[SENSOR->ALERT] Notificacao enviada | sensor={} status={}", reading.getSensorId(), reading.getStatus());
        } catch (Exception e) {
            log.warn("[SENSOR->ALERT] Fallback - alert-service indisponivel: {}", e.getMessage());
        }
    }

    public static class AlertPayload {
        private String sensorId, location, status;
        private Double temperature, humidity, soilMoisture;
        public AlertPayload() {}
        public AlertPayload(String sensorId, String location, String status,
                            Double temperature, Double humidity, Double soilMoisture) {
            this.sensorId = sensorId; this.location = location; this.status = status;
            this.temperature = temperature; this.humidity = humidity; this.soilMoisture = soilMoisture;
        }
        public String getSensorId()     { return sensorId; }
        public String getLocation()     { return location; }
        public String getStatus()       { return status; }
        public Double getTemperature()  { return temperature; }
        public Double getHumidity()     { return humidity; }
        public Double getSoilMoisture() { return soilMoisture; }
    }
}
