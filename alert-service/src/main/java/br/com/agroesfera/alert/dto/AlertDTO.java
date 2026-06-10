package br.com.agroesfera.alert.dto;

import br.com.agroesfera.alert.model.Alert;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class AlertDTO {

    public static class InternalRequest {
        private String sensorId, location, status;
        private Double temperature, humidity, soilMoisture;
        public InternalRequest() {}
        public String getSensorId()     { return sensorId; }
        public void   setSensorId(String v){ this.sensorId = v; }
        public String getLocation()     { return location; }
        public void   setLocation(String v){ this.location = v; }
        public String getStatus()       { return status; }
        public void   setStatus(String v){ this.status = v; }
        public Double getTemperature()  { return temperature; }
        public void   setTemperature(Double v){ this.temperature = v; }
        public Double getHumidity()     { return humidity; }
        public void   setHumidity(Double v){ this.humidity = v; }
        public Double getSoilMoisture() { return soilMoisture; }
        public void   setSoilMoisture(Double v){ this.soilMoisture = v; }
    }

    public static class ManualRequest {
        @NotBlank private String sensorId;
        @NotBlank private String location;
        @NotBlank private String severity;
        @NotBlank private String title;
        private String description;
        private Double temperatureReading, humidityReading, soilMoistureReading;
        public ManualRequest() {}
        public String getSensorId()              { return sensorId; }
        public void   setSensorId(String v)      { this.sensorId = v; }
        public String getLocation()              { return location; }
        public void   setLocation(String v)      { this.location = v; }
        public String getSeverity()              { return severity; }
        public void   setSeverity(String v)      { this.severity = v; }
        public String getTitle()                 { return title; }
        public void   setTitle(String v)         { this.title = v; }
        public String getDescription()           { return description; }
        public void   setDescription(String v)   { this.description = v; }
        public Double getTemperatureReading()    { return temperatureReading; }
        public void   setTemperatureReading(Double v){ this.temperatureReading = v; }
        public Double getHumidityReading()       { return humidityReading; }
        public void   setHumidityReading(Double v){ this.humidityReading = v; }
        public Double getSoilMoistureReading()   { return soilMoistureReading; }
        public void   setSoilMoistureReading(Double v){ this.soilMoistureReading = v; }
    }

    public static class ResolveRequest {
        @NotBlank private String resolvedBy;
        private String resolutionNotes;
        public ResolveRequest() {}
        public String getResolvedBy()            { return resolvedBy; }
        public void   setResolvedBy(String v)    { this.resolvedBy = v; }
        public String getResolutionNotes()       { return resolutionNotes; }
        public void   setResolutionNotes(String v){ this.resolutionNotes = v; }
    }

    public static class Response {
        private Long   id;
        private String sensorId, location, severity, status, title, description;
        private String resolvedBy, resolutionNotes;
        private Double temperatureReading, humidityReading, soilMoistureReading;
        private LocalDateTime createdAt, resolvedAt;

        public Response() {}

        public static Response from(Alert a) {
            Response r = new Response();
            r.id = a.getId(); r.sensorId = a.getSensorId(); r.location = a.getLocation();
            r.severity = a.getSeverity().name(); r.status = a.getStatus().name();
            r.title = a.getTitle(); r.description = a.getDescription();
            r.temperatureReading = a.getTemperatureReading();
            r.humidityReading    = a.getHumidityReading();
            r.soilMoistureReading = a.getSoilMoistureReading();
            r.resolvedBy = a.getResolvedBy(); r.resolutionNotes = a.getResolutionNotes();
            r.createdAt = a.getCreatedAt(); r.resolvedAt = a.getResolvedAt();
            return r;
        }

        public Long   getId()                    { return id; }
        public String getSensorId()              { return sensorId; }
        public String getLocation()              { return location; }
        public String getSeverity()              { return severity; }
        public String getStatus()                { return status; }
        public String getTitle()                 { return title; }
        public String getDescription()           { return description; }
        public Double getTemperatureReading()    { return temperatureReading; }
        public Double getHumidityReading()       { return humidityReading; }
        public Double getSoilMoistureReading()   { return soilMoistureReading; }
        public String getResolvedBy()            { return resolvedBy; }
        public String getResolutionNotes()       { return resolutionNotes; }
        public LocalDateTime getCreatedAt()      { return createdAt; }
        public LocalDateTime getResolvedAt()     { return resolvedAt; }
    }
}
