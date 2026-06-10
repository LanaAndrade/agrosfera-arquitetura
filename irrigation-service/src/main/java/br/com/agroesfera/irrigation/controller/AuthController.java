package br.com.agroesfera.irrigation.controller;

import br.com.agroesfera.irrigation.dto.ApiResponse;
import br.com.agroesfera.irrigation.dto.AuthDTO;
import br.com.agroesfera.irrigation.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticacao", description = "Endpoints de autenticacao JWT")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authManager;
    private final JwtTokenProvider      tokenProvider;

    @Value("${jwt.expiration}")
    private long expiration;

    public AuthController(AuthenticationManager authManager, JwtTokenProvider tokenProvider) {
        this.authManager   = authManager;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuario", description = "Retorna um token JWT.")
    public ResponseEntity<ApiResponse<AuthDTO.LoginResponse>> login(
            @Valid @RequestBody AuthDTO.LoginRequest request) {

        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        String token = tokenProvider.generateToken(auth.getName());
        log.info("[AUTH] Login bem-sucedido | usuario={}", auth.getName());

        AuthDTO.LoginResponse response = new AuthDTO.LoginResponse(token, "Bearer", auth.getName(), expiration / 1000);
        return ResponseEntity.ok(ApiResponse.ok("Login realizado com sucesso.", response));
    }
}
