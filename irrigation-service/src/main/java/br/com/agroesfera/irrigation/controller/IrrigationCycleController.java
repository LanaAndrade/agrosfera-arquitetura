package br.com.agroesfera.irrigation.controller;

import br.com.agroesfera.irrigation.dto.ApiResponse;
import br.com.agroesfera.irrigation.dto.IrrigationCycleDTO;
import br.com.agroesfera.irrigation.service.IrrigationCycleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/irrigation")
@Tag(name = "Irrigacao", description = "Gerenciamento de ciclos de irrigacao")
public class IrrigationCycleController {

    private final IrrigationCycleService service;

    public IrrigationCycleController(IrrigationCycleService service) { this.service = service; }

    @PostMapping
    @Operation(summary = "Agendar ciclo de irrigacao manualmente")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<IrrigationCycleDTO.Response>> schedule(
            @Valid @RequestBody IrrigationCycleDTO.Request request) {
        IrrigationCycleDTO.Response created = service.schedule(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(ApiResponse.ok("Ciclo agendado.", created));
    }

    @PostMapping("/auto")
    @Operation(summary = "[INTERNO] Receber acionamento automatico do alert-service")
    public ResponseEntity<ApiResponse<IrrigationCycleDTO.Response>> scheduleAuto(
            @RequestBody IrrigationCycleDTO.Request request) {
        IrrigationCycleDTO.Response created = service.schedule(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Ciclo agendado automaticamente.", created));
    }

    @PostMapping("/{id}/start")
    @Operation(summary = "Iniciar ciclo")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<IrrigationCycleDTO.Response>> start(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Ciclo iniciado.", service.start(id)));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "Concluir ciclo")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<IrrigationCycleDTO.Response>> complete(
            @PathVariable Long id, @Valid @RequestBody IrrigationCycleDTO.CompleteRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Ciclo concluido.", service.complete(id, request)));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancelar ciclo")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<IrrigationCycleDTO.Response>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Ciclo cancelado.", service.cancel(id)));
    }

    @GetMapping
    @Operation(summary = "Listar todos os ciclos")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<List<IrrigationCycleDTO.Response>>> findAll() {
        return ResponseEntity.ok(ApiResponse.ok(service.findAll()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar ciclo por ID")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<IrrigationCycleDTO.Response>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.findById(id)));
    }

    @GetMapping("/zone/{zoneId}")
    @Operation(summary = "Buscar ciclos por zona")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<List<IrrigationCycleDTO.Response>>> findByZone(@PathVariable String zoneId) {
        return ResponseEntity.ok(ApiResponse.ok(service.findByZone(zoneId)));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Filtrar por status (SCHEDULED, RUNNING, COMPLETED, CANCELLED, FAILED)")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<ApiResponse<List<IrrigationCycleDTO.Response>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ApiResponse.ok(service.findByStatus(status)));
    }
}
