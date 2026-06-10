package br.com.agroesfera.sensor.dto;

import br.com.agroesfera.sensor.model.SensorReading;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public class SensorReadingDTO {

    public static class Request {
        @NotBlank(message = "sensorId e obrigatorio")
        private String sensorId;
        @NotBlank(message = "location e obrigatorio")
        private String location;
        @NotNull(message = "temperature e obrigatoria") @DecimalMin("-50.0") @DecimalMax("100.0")
        private Double temperature;
        @NotNull(message = "humidity e obrigatoria") @DecimalMin("0.0") @DecimalMax("100.0")
        private Double humidity;
        @NotNull(message = "soilMoisture e obrigatoria") @DecimalMin("0.0") @DecimalMax("100.0")
        private Double soilMoisture;
        @NotNull(message = "luminosity e obrigatoria") @Min(0)
        private Double luminosity;
        private Double airQualityIndex;

        public Request() {}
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
    }

    public static class Response {
        private Long   id;
        private String sensorId;
        private String location;
        private Double temperature;
        private Double humidity;
        private Double soilMoisture;
        private Double luminosity;
        private Double airQualityIndex;
        private String status;
        private LocalDateTime recordedAt;

        public Response() {}

        public static Response from(SensorReading r) {
            Response resp = new Response();
            resp.id              = r.getId();
            resp.sensorId        = r.getSensorId();
            resp.location        = r.getLocation();
            resp.temperature     = r.getTemperature();
            resp.humidity        = r.getHumidity();
            resp.soilMoisture    = r.getSoilMoisture();
            resp.luminosity      = r.getLuminosity();
            resp.airQualityIndex = r.getAirQualityIndex();
            resp.status          = r.getStatus().name();
            resp.recordedAt      = r.getRecordedAt();
            return resp;
        }

        public Long   getId()              { return id; }
        public String getSensorId()        { return sensorId; }
        public String getLocation()        { return location; }
        public Double getTemperature()     { return temperature; }
        public Double getHumidity()        { return humidity; }
        public Double getSoilMoisture()    { return soilMoisture; }
        public Double getLuminosity()      { return luminosity; }
        public Double getAirQualityIndex() { return airQualityIndex; }
        public String getStatus()          { return status; }
        public LocalDateTime getRecordedAt(){ return recordedAt; }
    }
}
