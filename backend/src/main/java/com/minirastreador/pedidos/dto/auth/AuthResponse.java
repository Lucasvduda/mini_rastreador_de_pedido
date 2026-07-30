package com.minirastreador.pedidos.dto.auth;

/**
 * Resposta devolvida apos um cadastro ou login bem-sucedido.
 *
 * @param token token JWT que deve ser enviado no header
 *              {@code Authorization: Bearer <token>} nas proximas requisicoes
 */
public record AuthResponse(
        String token,
        Long id,
        String nome,
        String email
) {
}
