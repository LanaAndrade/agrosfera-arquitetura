package br.com.agroesfera.sensor.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_readings")
public class SensorReading {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "sensorId e obrigatorio")
    @Column(name = "sensor_id", nullable = false)
    private String sensorId;

    @NotBlank(message = "location e obrigatorio")
    @Column(nullable = false)
    private String location;

    @NotNull @DecimalMin("-50.0") @DecimalMax("100.0")
    @Column(nullable = false)
    private Double temperature;

    @NotNull @DecimalMin("0.0") @DecimalMax("100.0")
    @Column(nullable = false)
    private Double humidity;

    @NotNull @DecimalMin("0.0") @DecimalMax("100.0")
    @Column(name = "soil_moisture", nullable = false)
    private Double soilMoisture;

    @NotNull @Min(0)
    @Column(nullable = false)
    private Double luminosity;

    @Column(name = "air_quality_index")
    private Double airQualityIndex;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SensorStatus status = SensorStatus.NORMAL;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt = LocalDateTime.now();

    public SensorReading() {}

    public enum SensorStatus { NORMAL, WARNING, CRITICAL }

    @PrePersist
    public void prePersist() {
        if (recordedAt == null) recordedAt = LocalDateTime.now();
        if (status     == null) status     = SensorStatus.NORMAL;
        evaluateStatus();
    }

    public void evaluateStatus() {
        boolean critical = temperature > 40 || temperature < 5
                        || humidity    < 20 || humidity    > 95
                        || soilMoisture < 15;
        boolean warning  = temperature > 35 || temperature < 10
                        || humidity    < 30 || humidity    > 85
                        || soilMoisture < 25;
        if (critical)     this.status = SensorStatus.CRITICAL;
        else if (warning) this.status = SensorStatus.WARNING;
        else              this.status = SensorStatus.NORMAL;
    }

    // getters/setters
    public Long   getId()              { return id; }
    public void   setId(Long id)       { this.id = id; }
    public String getSensorId()        { return sensorId; }
    public void   setSensorId(String v){ this.sensorId = v; }
    public String getLocation()        { return location; }
    public void   setLocation(String v){ this.location = v; }
    public Double getTemperature()     { return temperature; }
    public void   setTemperature(Double v){ this.temperature = v; }
    public Double getHumidity()        { return humidity; }
    public void   setHumidity(Double v){ this.humidity = v; }
    public Double getSoilMoisture()    { return soilMoisture; }
    public void   setSoilMoisture(Double v){ this.soilMoisture = v; }
    public Double getLuminosity()      { return luminosity; }
    public void   setLuminosity(Double v){ this.luminosity = v; }
    public Double getAirQualityIndex() { return airQualityIndex; }
    public void   setAirQualityIndex(Double v){ this.airQualityIndex = v; }
    public SensorStatus getStatus()    { return status; }
    public void   setStatus(SensorStatus v){ this.status = v; }
    public LocalDateTime getRecordedAt()   { return recordedAt; }
    public void   setRecordedAt(LocalDateTime v){ this.recordedAt = v; }
}
