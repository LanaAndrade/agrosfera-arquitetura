package br.com.agroesfera.alert.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
public class Alert {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sensor_id", nullable = false) private String sensorId;
    @Column(nullable = false)                     private String location;

    @Enumerated(EnumType.STRING) @Column(nullable = false) private AlertSeverity severity;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private AlertStatus   status = AlertStatus.OPEN;

    @Column(nullable = false)              private String title;
    @Column(columnDefinition = "TEXT")     private String description;
    @Column(name = "temperature_reading")  private Double temperatureReading;
    @Column(name = "humidity_reading")     private Double humidityReading;
    @Column(name = "soil_moisture_reading")private Double soilMoistureReading;
    @Column(name = "resolved_by")          private String resolvedBy;
    @Column(name = "resolution_notes", columnDefinition = "TEXT") private String resolutionNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "resolved_at") private LocalDateTime resolvedAt;

    public Alert() {}

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (status    == null) status    = AlertStatus.OPEN;
    }

    public enum AlertSeverity { WARNING, CRITICAL }
    public enum AlertStatus   { OPEN, ACKNOWLEDGED, RESOLVED }

    public Long          getId()                        { return id; }
    public void          setId(Long v)                  { this.id = v; }
    public String        getSensorId()                  { return sensorId; }
    public void          setSensorId(String v)          { this.sensorId = v; }
    public String        getLocation()                  { return location; }
    public void          setLocation(String v)          { this.location = v; }
    public AlertSeverity getSeverity()                  { return severity; }
    public void          setSeverity(AlertSeverity v)   { this.severity = v; }
    public AlertStatus   getStatus()                    { return status; }
    public void          setStatus(AlertStatus v)       { this.status = v; }
    public String        getTitle()                     { return title; }
    public void          setTitle(String v)             { this.title = v; }
    public String        getDescription()               { return description; }
    public void          setDescription(String v)       { this.description = v; }
    public Double        getTemperatureReading()        { return temperatureReading; }
    public void          setTemperatureReading(Double v){ this.temperatureReading = v; }
    public Double        getHumidityReading()           { return humidityReading; }
    public void          setHumidityReading(Double v)   { this.humidityReading = v; }
    public Double        getSoilMoistureReading()       { return soilMoistureReading; }
    public void          setSoilMoistureReading(Double v){ this.soilMoistureReading = v; }
    public String        getResolvedBy()                { return resolvedBy; }
    public void          setResolvedBy(String v)        { this.resolvedBy = v; }
    public String        getResolutionNotes()           { return resolutionNotes; }
    public void          setResolutionNotes(String v)   { this.resolutionNotes = v; }
    public LocalDateTime getCreatedAt()                 { return createdAt; }
    public void          setCreatedAt(LocalDateTime v)  { this.createdAt = v; }
    public LocalDateTime getResolvedAt()                { return resolvedAt; }
    public void          setResolvedAt(LocalDateTime v) { this.resolvedAt = v; }
}
