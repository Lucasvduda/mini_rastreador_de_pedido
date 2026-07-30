package com.minirastreador.pedidos.service.impl;

import com.minirastreador.pedidos.dto.auth.AuthResponse;
import com.minirastreador.pedidos.dto.auth.LoginRequest;
import com.minirastreador.pedidos.dto.auth.RegistrarUsuarioRequest;
import com.minirastreador.pedidos.entity.Usuario;
import com.minirastreador.pedidos.exception.CredenciaisInvalidasException;
import com.minirastreador.pedidos.exception.EmailJaCadastradoException;
import com.minirastreador.pedidos.repository.UsuarioRepository;
import com.minirastreador.pedidos.security.JwtService;
import com.minirastreador.pedidos.security.UsuarioAutenticado;
import com.minirastreador.pedidos.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementacao das regras de cadastro e login.
 *
 * <p>Depende apenas de abstracoes ({@link UsuarioRepository}, {@link PasswordEncoder},
 * {@link JwtService}, {@link AuthenticationManager}), nunca de implementacoes
 * concretas, o que facilita testes unitarios com mocks (Dependency Inversion).</p>
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthServiceImpl(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Override
    @Transactional
    public AuthResponse registrar(RegistrarUsuarioRequest request) {
        String email = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmail(email)) {
            throw new EmailJaCadastradoException(email);
        }

        Usuario usuario = Usuario.builder()
                .nome(request.nome().trim())
                .email(email)
                .senha(passwordEncoder.encode(request.senha()))
                .build();

        usuario = usuarioRepository.save(usuario);

        String token = jwtService.gerarToken(new UsuarioAutenticado(usuario));
        return new AuthResponse(token, usuario.getId(), usuario.getNome(), usuario.getEmail());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.senha())
            );
        } catch (BadCredentialsException ex) {
            throw new CredenciaisInvalidasException();
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(CredenciaisInvalidasException::new);

        String token = jwtService.gerarToken(new UsuarioAutenticado(usuario));
        return new AuthResponse(token, usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
