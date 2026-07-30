package com.minirastreador.pedidos.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

/**
 * Responsavel exclusivamente por gerar e validar tokens JWT.
 *
 * <p>Isolar essa logica em um servico proprio (em vez de espalhar chamadas
 * a biblioteca JJWT pelo codigo) segue o principio da responsabilidade
 * unica e facilita trocar a estrategia de token no futuro, se necessario.</p>
 */
@Service
public class JwtService {

    private final SecretKey chaveAssinatura;
    private final long expiracaoMs;

    public JwtService(
            @Value("${app.jwt.secret}") String segredoBase64,
            @Value("${app.jwt.expiration-ms}") long expiracaoMs
    ) {
        this.chaveAssinatura = Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(segredoBase64));
        this.expiracaoMs = expiracaoMs;
    }

    public String gerarToken(UserDetails userDetails) {
        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + expiracaoMs);

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(chaveAssinatura)
                .compact();
    }

    public String extrairEmail(String token) {
        return extrairClaim(token, Claims::getSubject);
    }

    public boolean tokenValido(String token, UserDetails userDetails) {
        String email = extrairEmail(token);
        return email.equals(userDetails.getUsername()) && !tokenExpirado(token);
    }

    private boolean tokenExpirado(String token) {
        return extrairClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extrairClaim(String token, Function<Claims, T> resolvedor) {
        Claims claims = Jwts.parser()
                .verifyWith(chaveAssinatura)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolvedor.apply(claims);
    }
}
