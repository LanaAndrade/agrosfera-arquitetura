package br.com.agroesfera.irrigation.dto;

import br.com.agroesfera.irrigation.model.IrrigationCycle;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class IrrigationCycleDTO {

    public static class Request {
        @NotBlank(message = "zoneId e obrigatorio")     private String  zoneId;
        @NotBlank(message = "location e obrigatorio")   private String  location;
        @NotNull @Min(10) @Max(7200)                    private Integer plannedDurationSeconds;
        private String triggerType;
        private String triggeredBySensor;
        private Double soilMoistureBefore;
        private String notes;

        public Request() {}
        public String  getZoneId()                   { return zoneId; }
        public void    setZoneId(String v)           { this.zoneId = v; }
        public String  getLocation()                 { return location; }
        public void    setLocation(String v)         { this.location = v; }
        public Integer getPlannedDurationSeconds()   { return plannedDurationSeconds; }
        public void    setPlannedDurationSeconds(Integer v){ this.plannedDurationSeconds = v; }
        public String  getTriggerType()              { return triggerType; }
        public void    setTriggerType(String v)      { this.triggerType = v; }
        public String  getTriggeredBySensor()        { return triggeredBySensor; }
        public void    setTriggeredBySensor(String v){ this.triggeredBySensor = v; }
        public Double  getSoilMoistureBefore()       { return soilMoistureBefore; }
        public void    setSoilMoistureBefore(Double v){ this.soilMoistureBefore = v; }
        public String  getNotes()                    { return notes; }
        public void    setNotes(String v)            { this.notes = v; }
    }

    public static class Response {
        private Long   id;
        private String zoneId, location, triggerType, status, triggeredBySensor, notes;
        private Integer plannedDurationSeconds, actualDurationSeconds;
        private Double  waterVolumeLiters, soilMoistureBefore, soilMoistureAfter;
        private LocalDateTime scheduledAt, startedAt, completedAt, createdAt;

        public Response() {}

        public static Response from(IrrigationCycle c) {
            Response r = new Response();
            r.id = c.getId(); r.zoneId = c.getZoneId(); r.location = c.getLocation();
            r.triggerType = c.getTriggerType().name(); r.status = c.getStatus().name();
            r.plannedDurationSeconds = c.getPlannedDurationSeconds();
            r.actualDurationSeconds  = c.getActualDurationSeconds();
            r.waterVolumeLiters      = c.getWaterVolumeLiters();
            r.soilMoistureBefore     = c.getSoilMoistureBefore();
            r.soilMoistureAfter      = c.getSoilMoistureAfter();
            r.triggeredBySensor      = c.getTriggeredBySensor();
            r.notes = c.getNotes(); r.scheduledAt = c.getScheduledAt();
            r.startedAt = c.getStartedAt(); r.completedAt = c.getCompletedAt();
            r.createdAt = c.getCreatedAt();
            return r;
        }

        public Long   getId()                      { return id; }
        public String getZoneId()                  { return zoneId; }
        public String getLocation()                { return location; }
        public String getTriggerType()             { return triggerType; }
        public String getStatus()                  { return status; }
        public Integer getPlannedDurationSeconds() { return plannedDurationSeconds; }
        public Integer getActualDurationSeconds()  { return actualDurationSeconds; }
        public Double  getWaterVolumeLiters()      { return waterVolumeLiters; }
        public Double  getSoilMoistureBefore()     { return soilMoistureBefore; }
        public Double  getSoilMoistureAfter()      { return soilMoistureAfter; }
        public String  getTriggeredBySensor()      { return triggeredBySensor; }
        public String  getNotes()                  { return notes; }
        public LocalDateTime getScheduledAt()      { return scheduledAt; }
        public LocalDateTime getStartedAt()        { return startedAt; }
        public LocalDateTime getCompletedAt()      { return completedAt; }
        public LocalDateTime getCreatedAt()        { return createdAt; }
    }

    public static class CompleteRequest {
        @NotNull private Integer actualDurationSeconds;
        private Double soilMoistureAfter;
        private Double waterVolumeLiters;

        public CompleteRequest() {}
        public Integer getActualDurationSeconds()    { return actualDurationSeconds; }
        public void    setActualDurationSeconds(Integer v){ this.actualDurationSeconds = v; }
        public Double  getSoilMoistureAfter()        { return soilMoistureAfter; }
        public void    setSoilMoistureAfter(Double v){ this.soilMoistureAfter = v; }
        public Double  getWaterVolumeLiters()        { return waterVolumeLiters; }
        public void    setWaterVolumeLiters(Double v){ this.waterVolumeLiters = v; }
    }
}
