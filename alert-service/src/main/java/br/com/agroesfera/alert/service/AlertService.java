package br.com.agroesfera.alert.service;

import br.com.agroesfera.alert.dto.AlertDTO;
import br.com.agroesfera.alert.exception.BusinessException;
import br.com.agroesfera.alert.exception.ResourceNotFoundException;
import br.com.agroesfera.alert.model.Alert;
import br.com.agroesfera.alert.model.Alert.*;
import br.com.agroesfera.alert.repository.AlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);
    private final AlertRepository repository;
    private final RestTemplate restTemplate;

    @Value("${irrigation.service.url}")
    private String irrigationServiceUrl;

    public AlertService(AlertRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    public AlertDTO.Response createFromSensor(AlertDTO.InternalRequest request) {
        AlertSeverity severity = "CRITICAL".equalsIgnoreCase(request.getStatus())
                ? AlertSeverity.CRITICAL : AlertSeverity.WARNING;

        String title = buildTitle(severity, request.getTemperature(), request.getHumidity(), request.getSoilMoisture());

        Alert alert = new Alert();
        alert.setSensorId(request.getSensorId());
        alert.setLocation(request.getLocation());
        alert.setSeverity(severity);
        alert.setStatus(AlertStatus.OPEN);
        alert.setTitle(title);
        alert.setDescription("Alerta gerado automaticamente pelo sensor-service.");
        alert.setTemperatureReading(request.getTemperature());
        alert.setHumidityReading(request.getHumidity());
        alert.setSoilMoistureReading(request.getSoilMoisture());

        Alert saved = repository.save(alert);
        log.warn("[ALERT] Novo alerta | id={} severity={} sensor={}", saved.getId(), saved.getSeverity(), saved.getSensorId());

        // Se for CRITICAL, aciona automaticamente o irrigation-service
        if (severity == AlertSeverity.CRITICAL) {
            triggerIrrigation(saved);
        }

        return AlertDTO.Response.from(saved);
    }

    public AlertDTO.Response createManual(AlertDTO.ManualRequest request) {
        AlertSeverity severity;
        try { severity = AlertSeverity.valueOf(request.getSeverity().toUpperCase()); }
        catch (IllegalArgumentException e) { throw new BusinessException("severity invalido: " + request.getSeverity()); }

        Alert alert = new Alert();
        alert.setSensorId(request.getSensorId());
        alert.setLocation(request.getLocation());
        alert.setSeverity(severity);
        alert.setTitle(request.getTitle());
        alert.setDescription(request.getDescription());
        alert.setTemperatureReading(request.getTemperatureReading());
        alert.setHumidityReading(request.getHumidityReading());
        alert.setSoilMoistureReading(request.getSoilMoistureReading());

        Alert saved = repository.save(alert);
        log.info("[ALERT] Alerta manual | id={}", saved.getId());
        return AlertDTO.Response.from(saved);
    }

    public AlertDTO.Response acknowledge(Long id) {
        Alert alert = findOrThrow(id);
        if (alert.getStatus() != AlertStatus.OPEN)
            throw new BusinessException("Apenas alertas OPEN podem ser reconhecidos. Status: " + alert.getStatus());
        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        return AlertDTO.Response.from(repository.save(alert));
    }

    public AlertDTO.Response resolve(Long id, AlertDTO.ResolveRequest request) {
        Alert alert = findOrThrow(id);
        if (alert.getStatus() == AlertStatus.RESOLVED)
            throw new BusinessException("Alerta ja esta resolvido.");
        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedBy(request.getResolvedBy());
        alert.setResolutionNotes(request.getResolutionNotes());
        alert.setResolvedAt(LocalDateTime.now());
        log.info("[ALERT] Alerta resolvido | id={} por={}", id, request.getResolvedBy());
        return AlertDTO.Response.from(repository.save(alert));
    }

    public AlertDTO.Response findById(Long id)              { return AlertDTO.Response.from(findOrThrow(id)); }
    public List<AlertDTO.Response> findAll()                { return repository.findAll().stream().map(AlertDTO.Response::from).toList(); }
    public List<AlertDTO.Response> findBySensor(String sid) { return repository.findBySensorIdOrderByCreatedAtDesc(sid).stream().map(AlertDTO.Response::from).toList(); }

    public List<AlertDTO.Response> findByStatus(String status) {
        try {
            AlertStatus as = AlertStatus.valueOf(status.toUpperCase());
            return repository.findByStatusOrderByCreatedAtDesc(as).stream().map(AlertDTO.Response::from).toList();
        } catch (IllegalArgumentException e) {
            throw new BusinessException("status invalido: " + status + ". Use OPEN, ACKNOWLEDGED ou RESOLVED.");
        }
    }

    public Map<String, Long> summary() {
        return Map.of(
                "open",         repository.countByStatus(AlertStatus.OPEN),
                "acknowledged", repository.countByStatus(AlertStatus.ACKNOWLEDGED),
                "resolved",     repository.countByStatus(AlertStatus.RESOLVED),
                "total",        repository.count()
        );
    }

    private void triggerIrrigation(Alert alert) {
        try {
            IrrigationAutoPayload payload = new IrrigationAutoPayload(
                    alert.getLocation(),
                    alert.getLocation(),
                    300,
                    "SENSOR_ALERT",
                    alert.getSensorId(),
                    alert.getSoilMoistureReading()
            );
            restTemplate.postForEntity(
                    irrigationServiceUrl + "/api/v1/irrigation/auto",
                    payload,
                    Void.class
            );
            log.info("[ALERT->IRRIGATION] Irrigacao acionada automaticamente | alertId={} zona={}", alert.getId(), alert.getLocation());
        } catch (Exception e) {
            log.warn("[ALERT->IRRIGATION] Fallback - irrigation-service indisponivel: {}", e.getMessage());
            // Nao propaga — o alerta foi salvo com sucesso independentemente
        }
    }

    private Alert findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta nao encontrado com id: " + id));
    }

    private String buildTitle(AlertSeverity severity, Double temp, Double humidity, Double soil) {
        StringBuilder sb = new StringBuilder("[").append(severity.name()).append("] ");
        if (temp    != null && (temp > 35 || temp < 10))  sb.append("Temperatura fora do limite (").append(temp).append("C). ");
        if (humidity != null && (humidity < 30 || humidity > 85)) sb.append("Umidade fora do limite (").append(humidity).append("%). ");
        if (soil    != null && soil < 25)                 sb.append("Solo seco (").append(soil).append("%). ");
        return sb.toString().trim();
    }

    // Payload interno para o irrigation-service
    public static class IrrigationAutoPayload {
        private String zoneId, location, triggerType, triggeredBySensor;
        private Integer plannedDurationSeconds;
        private Double soilMoistureBefore;

        public IrrigationAutoPayload() {}
        public IrrigationAutoPayload(String zoneId, String location, Integer plannedDurationSeconds,
                                     String triggerType, String triggeredBySensor, Double soilMoistureBefore) {
            this.zoneId = zoneId;
            this.location = location;
            this.plannedDurationSeconds = plannedDurationSeconds;
            this.triggerType = triggerType;
            this.triggeredBySensor = triggeredBySensor;
            this.soilMoistureBefore = soilMoistureBefore;
        }
        public String  getZoneId()                   { return zoneId; }
        public String  getLocation()                 { return location; }
        public Integer getPlannedDurationSeconds()   { return plannedDurationSeconds; }
        public String  getTriggerType()              { return triggerType; }
        public String  getTriggeredBySensor()        { return triggeredBySensor; }
        public Double  getSoilMoistureBefore()       { return soilMoistureBefore; }
    }
}
