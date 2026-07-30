package com.minirastreador.pedidos.controller;

import com.minirastreador.pedidos.dto.auth.AuthResponse;
import com.minirastreador.pedidos.dto.auth.LoginRequest;
import com.minirastreador.pedidos.dto.auth.RegistrarUsuarioRequest;
import com.minirastreador.pedidos.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints publicos de autenticacao: cadastro e login.
 * Nao exigem token JWT (ver {@link com.minirastreador.pedidos.config.SecurityConfig}).
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticacao", description = "Cadastro e login de usuarios")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Cadastra um novo usuario e retorna um token JWT")
    @PostMapping("/registrar")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegistrarUsuarioRequest request) {
        AuthResponse resposta = authService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @Operation(summary = "Autentica um usuario existente e retorna um token JWT")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
