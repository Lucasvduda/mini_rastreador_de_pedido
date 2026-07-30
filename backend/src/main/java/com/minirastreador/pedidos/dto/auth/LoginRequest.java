package com.minirastreador.pedidos.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Credenciais utilizadas para autenticacao (login).
 */
public record LoginRequest(

        @NotBlank(message = "O e-mail eh obrigatorio")
        @Email(message = "Informe um e-mail valido")
        String email,

        @NotBlank(message = "A senha eh obrigatoria")
        String senha
) {
}
