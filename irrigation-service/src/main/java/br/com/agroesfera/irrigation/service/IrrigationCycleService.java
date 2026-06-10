package br.com.agroesfera.irrigation.service;

import br.com.agroesfera.irrigation.dto.IrrigationCycleDTO;
import br.com.agroesfera.irrigation.exception.BusinessException;
import br.com.agroesfera.irrigation.exception.ResourceNotFoundException;
import br.com.agroesfera.irrigation.model.IrrigationCycle;
import br.com.agroesfera.irrigation.model.IrrigationCycle.*;
import br.com.agroesfera.irrigation.repository.IrrigationCycleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class IrrigationCycleService {

    private static final Logger log = LoggerFactory.getLogger(IrrigationCycleService.class);
    private final IrrigationCycleRepository repository;
    private final RestTemplate restTemplate;

    @Value("${sensor.service.url}")
    private String sensorServiceUrl;

    public IrrigationCycleService(IrrigationCycleRepository repository, RestTemplate restTemplate) {
        this.repository = repository;
        this.restTemplate = restTemplate;
    }

    public IrrigationCycleDTO.Response schedule(IrrigationCycleDTO.Request request) {
        repository.findFirstByZoneIdAndStatus(request.getZoneId(), CycleStatus.RUNNING)
                .ifPresent(c -> { throw new BusinessException(
                        "Zona " + request.getZoneId() + " ja possui ciclo em execucao (id=" + c.getId() + ")."); });

        TriggerType trigger = parseTriggerType(request.getTriggerType());
        IrrigationCycle cycle = new IrrigationCycle();
        cycle.setZoneId(request.getZoneId());
        cycle.setLocation(request.getLocation());
        cycle.setTriggerType(trigger);
        cycle.setPlannedDurationSeconds(request.getPlannedDurationSeconds());
        cycle.setSoilMoistureBefore(request.getSoilMoistureBefore());
        cycle.setTriggeredBySensor(request.getTriggeredBySensor());
        cycle.setNotes(request.getNotes());
        cycle.setStatus(CycleStatus.SCHEDULED);

        IrrigationCycle saved = repository.save(cycle);
        log.info("[IRRIGATION] Ciclo agendado | zone={} id={} trigger={}", saved.getZoneId(), saved.getId(), saved.getTriggerType());
        return IrrigationCycleDTO.Response.from(saved);
    }

    public IrrigationCycleDTO.Response start(Long id) {
        IrrigationCycle cycle = findOrThrow(id);
        if (cycle.getStatus() != CycleStatus.SCHEDULED)
            throw new BusinessException("Apenas ciclos SCHEDULED podem ser iniciados. Status: " + cycle.getStatus());
        cycle.setStatus(CycleStatus.RUNNING);
        cycle.setStartedAt(LocalDateTime.now());
        IrrigationCycle saved = repository.save(cycle);
        log.info("[IRRIGATION] Ciclo iniciado | id={}", id);
        return IrrigationCycleDTO.Response.from(saved);
    }

    public IrrigationCycleDTO.Response complete(Long id, IrrigationCycleDTO.CompleteRequest req) {
        IrrigationCycle cycle = findOrThrow(id);
        if (cycle.getStatus() != CycleStatus.RUNNING)
            throw new BusinessException("Apenas ciclos RUNNING podem ser concluidos. Status: " + cycle.getStatus());
        cycle.setStatus(CycleStatus.COMPLETED);
        cycle.setCompletedAt(LocalDateTime.now());
        cycle.setActualDurationSeconds(req.getActualDurationSeconds());
        cycle.setSoilMoistureAfter(req.getSoilMoistureAfter());
        cycle.setWaterVolumeLiters(req.getWaterVolumeLiters());
        IrrigationCycle saved = repository.save(cycle);
        log.info("[IRRIGATION] Ciclo concluido | id={}", id);
        return IrrigationCycleDTO.Response.from(saved);
    }

    public IrrigationCycleDTO.Response cancel(Long id) {
        IrrigationCycle cycle = findOrThrow(id);
        if (cycle.getStatus() == CycleStatus.COMPLETED || cycle.getStatus() == CycleStatus.CANCELLED)
            throw new BusinessException("Ciclo ja esta " + cycle.getStatus() + ".");
        cycle.setStatus(CycleStatus.CANCELLED);
        cycle.setCompletedAt(LocalDateTime.now());
        IrrigationCycle saved = repository.save(cycle);
        log.info("[IRRIGATION] Ciclo cancelado | id={}", id);
        return IrrigationCycleDTO.Response.from(saved);
    }

    public IrrigationCycleDTO.Response findById(Long id) { return IrrigationCycleDTO.Response.from(findOrThrow(id)); }
    public List<IrrigationCycleDTO.Response> findAll()   { return repository.findAll().stream().map(IrrigationCycleDTO.Response::from).toList(); }

    public List<IrrigationCycleDTO.Response> findByZone(String zoneId) {
        return repository.findByZoneIdOrderByCreatedAtDesc(zoneId).stream().map(IrrigationCycleDTO.Response::from).toList();
    }

    public List<IrrigationCycleDTO.Response> findByStatus(String status) {
        CycleStatus cs = parseCycleStatus(status);
        return repository.findByStatusOrderByCreatedAtDesc(cs).stream().map(IrrigationCycleDTO.Response::from).toList();
    }

    private IrrigationCycle findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ciclo nao encontrado com id: " + id));
    }

    private TriggerType parseTriggerType(String value) {
        if (value == null) return TriggerType.MANUAL;
        try { return TriggerType.valueOf(value.toUpperCase()); }
        catch (IllegalArgumentException e) { throw new BusinessException("triggerType invalido: " + value); }
    }

    private CycleStatus parseCycleStatus(String value) {
        try { return CycleStatus.valueOf(value.toUpperCase()); }
        catch (IllegalArgumentException e) { throw new BusinessException("status invalido: " + value); }
    }
}
