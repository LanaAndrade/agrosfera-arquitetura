package br.com.agroesfera.alert.controller;

import br.com.agroesfera.alert.dto.AlertDTO;
import br.com.agroesfera.alert.dto.ApiResponse;
import br.com.agroesfera.alert.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/alerts")
@Tag(name = "Alertas", description = "Gerenciamento de alertas de anomalias ambientais")
public class AlertController {

    private final AlertService service;

    public AlertController(AlertService service) { this.service = service; }

    @PostMapping("/internal")
    @Operation(summary = "[INTERNO] Receber alerta do sensor-service")
    public ResponseEntity<ApiResponse<AlertDTO.Response>> receiveInternal(
            @RequestBody AlertDTO.InternalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Alerta registrado.", service.createFromSensor(request)));
    }

    @PostMapping
    @Operation(summary = "Criar alerta manualmente")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<AlertDTO.Response>> createManual(
            @Valid @RequestBody AlertDTO.ManualRequest request) {
        AlertDTO.Response created = service.createManual(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(ApiResponse.ok("Alerta criado.", created));
    }

    @GetMapping
    @Operation(summary = "Listar todos os alertas")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<List<AlertDTO.Response>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(service.findAll()));
    }

    @GetMapping("/summary")
    @Operation(summary = "Resumo de alertas por status")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<Map<String, Long>>> summary() {
        return ResponseEntity.ok(ApiResponse.ok(service.summary()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar alerta por ID")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<AlertDTO.Response>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.findById(id)));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Filtrar por status (OPEN, ACKNOWLEDGED, RESOLVED)")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<List<AlertDTO.Response>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ApiResponse.ok(service.findByStatus(status)));
    }

    @GetMapping("/sensor/{sensorId}")
    @Operation(summary = "Buscar alertas por sensor")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<List<AlertDTO.Response>>> findBySensor(@PathVariable String sensorId) {
        return ResponseEntity.ok(ApiResponse.ok(service.findBySensor(sensorId)));
    }

    @PostMapping("/{id}/acknowledge")
    @Operation(summary = "Reconhecer alerta")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<AlertDTO.Response>> acknowledge(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Alerta reconhecido.", service.acknowledge(id)));
    }

    @PostMapping("/{id}/resolve")
    @Operation(summary = "Resolver alerta")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<AlertDTO.Response>> resolve(
            @PathVariable Long id, @Valid @RequestBody AlertDTO.ResolveRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Alerta resolvido.", service.resolve(id, request)));
    }
}
