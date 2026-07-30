package com.minirastreador.pedidos.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Formato padronizado de resposta de erro devolvido pela API
 * (ver {@link com.minirastreador.pedidos.exception.GlobalExceptionHandler}).
 */
public record ErroResponse(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        List<String> detalhes
) {
    public ErroResponse(int status, String erro, String mensagem) {
        this(LocalDateTime.now(), status, erro, mensagem, List.of());
    }

    public ErroResponse(int status, String erro, String mensagem, List<String> detalhes) {
        this(LocalDateTime.now(), status, erro, mensagem, detalhes);
    }
}
