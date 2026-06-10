package br.com.agroesfera.sensor.controller;

import br.com.agroesfera.sensor.dto.ApiResponse;
import br.com.agroesfera.sensor.dto.SensorReadingDTO;
import br.com.agroesfera.sensor.service.SensorReadingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/readings")
@Tag(name = "Leituras de Sensores", description = "CRUD de leituras dos sensores IoT")
@SecurityRequirement(name = "BearerAuth")
public class SensorReadingController {

    private final SensorReadingService service;

    public SensorReadingController(SensorReadingService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Registrar leitura")
    public ResponseEntity<ApiResponse<SensorReadingDTO.Response>> create(
            @Valid @RequestBody SensorReadingDTO.Request request) {
        SensorReadingDTO.Response created = service.save(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location)
                .body(ApiResponse.ok("Leitura registrada com sucesso.", created));
    }

    @GetMapping
    @Operation(summary = "Listar todas as leituras")
    public ResponseEntity<ApiResponse<List<SensorReadingDTO.Response>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(service.findAll()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar leitura por ID")
    public ResponseEntity<ApiResponse<SensorReadingDTO.Response>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.findById(id)));
    }

    @GetMapping("/sensor/{sensorId}")
    @Operation(summary = "Buscar leituras por sensor")
    public ResponseEntity<ApiResponse<List<SensorReadingDTO.Response>>> findBySensor(
            @PathVariable String sensorId) {
        return ResponseEntity.ok(ApiResponse.ok(service.findBySensorId(sensorId)));
    }

    @GetMapping("/anomalies")
    @Operation(summary = "Listar anomalias (WARNING ou CRITICAL)")
    public ResponseEntity<ApiResponse<List<SensorReadingDTO.Response>>> findAnomalies() {
        return ResponseEntity.ok(ApiResponse.ok(service.findAnomalies()));
    }

    @GetMapping("/range")
    @Operation(summary = "Buscar leituras por intervalo de data/hora")
    public ResponseEntity<ApiResponse<List<SensorReadingDTO.Response>>> findByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return ResponseEntity.ok(ApiResponse.ok(service.findByDateRange(start, end)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover leitura por ID")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
