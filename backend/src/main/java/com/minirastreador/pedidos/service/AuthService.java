package com.minirastreador.pedidos.service;

import com.minirastreador.pedidos.dto.auth.AuthResponse;
import com.minirastreador.pedidos.dto.auth.LoginRequest;
import com.minirastreador.pedidos.dto.auth.RegistrarUsuarioRequest;

/**
 * Regras de negocio relacionadas a cadastro e autenticacao de usuarios.
 */
public interface AuthService {

    AuthResponse registrar(RegistrarUsuarioRequest request);

    AuthResponse login(LoginRequest request);
}
