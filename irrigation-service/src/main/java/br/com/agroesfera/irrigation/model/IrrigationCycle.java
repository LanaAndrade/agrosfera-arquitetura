package br.com.agroesfera.irrigation.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "irrigation_cycles")
public class IrrigationCycle {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank @Column(name = "zone_id", nullable = false)
    private String zoneId;

    @NotBlank @Column(nullable = false)
    private String location;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TriggerType triggerType = TriggerType.MANUAL;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private CycleStatus status = CycleStatus.SCHEDULED;

    @NotNull @Min(10) @Max(7200)
    @Column(name = "planned_duration_seconds", nullable = false)
    private Integer plannedDurationSeconds;

    @Column(name = "actual_duration_seconds")  private Integer actualDurationSeconds;
    @Column(name = "water_volume_liters")      private Double  waterVolumeLiters;
    @Column(name = "soil_moisture_before")     private Double  soilMoistureBefore;
    @Column(name = "soil_moisture_after")      private Double  soilMoistureAfter;
    @Column(name = "triggered_by_sensor")      private String  triggeredBySensor;
    @Column(name = "notes")                    private String  notes;

    @Column(name = "scheduled_at", nullable = false)  private LocalDateTime scheduledAt  = LocalDateTime.now();
    @Column(name = "started_at")                      private LocalDateTime startedAt;
    @Column(name = "completed_at")                    private LocalDateTime completedAt;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt = LocalDateTime.now();

    public IrrigationCycle() {}

    @PrePersist
    public void prePersist() {
        if (createdAt   == null) createdAt   = LocalDateTime.now();
        if (scheduledAt == null) scheduledAt = LocalDateTime.now();
        if (status      == null) status      = CycleStatus.SCHEDULED;
        if (triggerType == null) triggerType = TriggerType.MANUAL;
    }

    public enum TriggerType  { MANUAL, AUTOMATIC, SENSOR_ALERT }
    public enum CycleStatus  { SCHEDULED, RUNNING, COMPLETED, CANCELLED, FAILED }

    public Long          getId()                       { return id; }
    public void          setId(Long v)                 { this.id = v; }
    public String        getZoneId()                   { return zoneId; }
    public void          setZoneId(String v)           { this.zoneId = v; }
    public String        getLocation()                 { return location; }
    public void          setLocation(String v)         { this.location = v; }
    public TriggerType   getTriggerType()              { return triggerType; }
    public void          setTriggerType(TriggerType v) { this.triggerType = v; }
    public CycleStatus   getStatus()                   { return status; }
    public void          setStatus(CycleStatus v)      { this.status = v; }
    public Integer       getPlannedDurationSeconds()   { return plannedDurationSeconds; }
    public void          setPlannedDurationSeconds(Integer v){ this.plannedDurationSeconds = v; }
    public Integer       getActualDurationSeconds()    { return actualDurationSeconds; }
    public void          setActualDurationSeconds(Integer v){ this.actualDurationSeconds = v; }
    public Double        getWaterVolumeLiters()        { return waterVolumeLiters; }
    public void          setWaterVolumeLiters(Double v){ this.waterVolumeLiters = v; }
    public Double        getSoilMoistureBefore()       { return soilMoistureBefore; }
    public void          setSoilMoistureBefore(Double v){ this.soilMoistureBefore = v; }
    public Double        getSoilMoistureAfter()        { return soilMoistureAfter; }
    public void          setSoilMoistureAfter(Double v){ this.soilMoistureAfter = v; }
    public String        getTriggeredBySensor()        { return triggeredBySensor; }
    public void          setTriggeredBySensor(String v){ this.triggeredBySensor = v; }
    public String        getNotes()                    { return notes; }
    public void          setNotes(String v)            { this.notes = v; }
    public LocalDateTime getScheduledAt()              { return scheduledAt; }
    public void          setScheduledAt(LocalDateTime v){ this.scheduledAt = v; }
    public LocalDateTime getStartedAt()                { return startedAt; }
    public void          setStartedAt(LocalDateTime v) { this.startedAt = v; }
    public LocalDateTime getCompletedAt()              { return completedAt; }
    public void          setCompletedAt(LocalDateTime v){ this.completedAt = v; }
    public LocalDateTime getCreatedAt()                { return createdAt; }
    public void          setCreatedAt(LocalDateTime v) { this.createdAt = v; }
}
