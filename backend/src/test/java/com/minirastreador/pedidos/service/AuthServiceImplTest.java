package com.minirastreador.pedidos.service;

import com.minirastreador.pedidos.dto.auth.AuthResponse;
import com.minirastreador.pedidos.dto.auth.LoginRequest;
import com.minirastreador.pedidos.dto.auth.RegistrarUsuarioRequest;
import com.minirastreador.pedidos.entity.Usuario;
import com.minirastreador.pedidos.exception.CredenciaisInvalidasException;
import com.minirastreador.pedidos.exception.EmailJaCadastradoException;
import com.minirastreador.pedidos.repository.UsuarioRepository;
import com.minirastreador.pedidos.security.JwtService;
import com.minirastreador.pedidos.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder().id(1L).nome("Fulano").email("fulano@teste.com").senha("hash-da-senha").build();
    }

    @Test
    void deveRegistrarNovoUsuarioComSucesso() {
        RegistrarUsuarioRequest request = new RegistrarUsuarioRequest("Fulano", "fulano@teste.com", "senha123");

        when(usuarioRepository.existsByEmail("fulano@teste.com")).thenReturn(false);
        when(passwordEncoder.encode("senha123")).thenReturn("hash-da-senha");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(jwtService.gerarToken(any())).thenReturn("token-jwt-fake");

        AuthResponse resposta = authService.registrar(request);

        assertThat(resposta.token()).isEqualTo("token-jwt-fake");
        assertThat(resposta.email()).isEqualTo("fulano@teste.com");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void deveLancarExcecaoAoRegistrarEmailJaExistente() {
        RegistrarUsuarioRequest request = new RegistrarUsuarioRequest("Fulano", "fulano@teste.com", "senha123");
        when(usuarioRepository.existsByEmail("fulano@teste.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrar(request))
                .isInstanceOf(EmailJaCadastradoException.class);

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveAutenticarUsuarioComCredenciaisValidas() {
        LoginRequest request = new LoginRequest("fulano@teste.com", "senha123");

        when(usuarioRepository.findByEmail("fulano@teste.com")).thenReturn(Optional.of(usuario));
        when(jwtService.gerarToken(any())).thenReturn("token-jwt-fake");

        AuthResponse resposta = authService.login(request);

        assertThat(resposta.token()).isEqualTo("token-jwt-fake");
        assertThat(resposta.nome()).isEqualTo("Fulano");
    }

    @Test
    void deveLancarExcecaoParaCredenciaisInvalidas() {
        LoginRequest request = new LoginRequest("fulano@teste.com", "senhaErrada");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("invalido"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(CredenciaisInvalidasException.class);
    }
}
