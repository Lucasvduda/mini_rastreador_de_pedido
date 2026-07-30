package com.minirastreador.pedidos.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Dados necessarios para o cadastro de um novo usuario.
 */
public record RegistrarUsuarioRequest(

        @NotBlank(message = "O nome eh obrigatorio")
        @Size(min = 2, max = 120, message = "O nome deve ter entre 2 e 120 caracteres")
        String nome,

        @NotBlank(message = "O e-mail eh obrigatorio")
        @Email(message = "Informe um e-mail valido")
        String email,

        @NotBlank(message = "A senha eh obrigatoria")
        @Size(min = 6, max = 100, message = "A senha deve ter no minimo 6 caracteres")
        String senha
) {
}
