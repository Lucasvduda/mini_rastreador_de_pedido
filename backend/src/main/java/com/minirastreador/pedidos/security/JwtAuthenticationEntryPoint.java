package com.minirastreador.pedidos.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minirastreador.pedidos.dto.ErroResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Garante que requisicoes sem token (ou com token invalido) recebam uma
 * resposta {@code 401 Unauthorized} no mesmo formato JSON padronizado do
 * restante da API, em vez do {@code 403 Forbidden} generico que o Spring
 * Security devolveria por padrao.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    public JwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        ErroResponse corpo = new ErroResponse(
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                "E necessario autenticar-se para acessar este recurso"
        );
        response.getWriter().write(objectMapper.writeValueAsString(corpo));
    }
}
