package com.minirastreador.pedidos.service;

import com.minirastreador.pedidos.dto.pedido.AtualizarStatusRequest;
import com.minirastreador.pedidos.dto.pedido.CriarPedidoRequest;
import com.minirastreador.pedidos.dto.pedido.ItemPedidoRequest;
import com.minirastreador.pedidos.dto.pedido.PedidoResponse;
import com.minirastreador.pedidos.entity.Pedido;
import com.minirastreador.pedidos.entity.StatusPedido;
import com.minirastreador.pedidos.entity.Usuario;
import com.minirastreador.pedidos.exception.RecursoNaoEncontradoException;
import com.minirastreador.pedidos.exception.TransicaoStatusInvalidaException;
import com.minirastreador.pedidos.mapper.PedidoMapper;
import com.minirastreador.pedidos.repository.PedidoRepository;
import com.minirastreador.pedidos.repository.UsuarioRepository;
import com.minirastreador.pedidos.service.impl.PedidoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceImplTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PedidoMapper pedidoMapper;

    @InjectMocks
    private PedidoServiceImpl pedidoService;

    private Usuario usuario;
    private Pedido pedido;

    @BeforeEach
    void setUp() {
        // StatusTransitionValidator eh uma classe concreta e leve; usamos a
        // instancia real para validar o comportamento fim a fim das regras
        // de transicao dentro do service.
        pedidoService = new PedidoServiceImpl(pedidoRepository, usuarioRepository, pedidoMapper, new StatusTransitionValidator());

        usuario = Usuario.builder().id(1L).nome("Fulano").email("fulano@teste.com").senha("hash").build();

        pedido = Pedido.builder()
                .id(10L)
                .cliente("Cliente Teste")
                .enderecoEntrega("Rua Teste, 123")
                .status(StatusPedido.RECEBIDO)
                .usuario(usuario)
                .build();
    }

    @Test
    void deveCriarPedidoComSucesso() {
        CriarPedidoRequest request = new CriarPedidoRequest(
                "Cliente Teste",
                "Rua Teste, 123",
                List.of(new ItemPedidoRequest("Pizza", 2))
        );
        PedidoResponse respostaEsperada = new PedidoResponse(10L, "Cliente Teste", "Rua Teste, 123", StatusPedido.RECEBIDO, List.of(), null, null);

        when(usuarioRepository.findByEmail(anyString())).thenReturn(Optional.of(usuario));
        when(pedidoMapper.paraEntidade(request, usuario)).thenReturn(pedido);
        when(pedidoRepository.save(pedido)).thenReturn(pedido);
        when(pedidoMapper.paraResponse(pedido)).thenReturn(respostaEsperada);

        PedidoResponse resultado = pedidoService.criar(request, "fulano@teste.com");

        assertThat(resultado).isEqualTo(respostaEsperada);
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void deveLancarExcecaoAoCriarPedidoParaUsuarioInexistente() {
        CriarPedidoRequest request = new CriarPedidoRequest("Cliente", "Endereco", List.of(new ItemPedidoRequest("Suco", 1)));
        when(usuarioRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pedidoService.criar(request, "inexistente@teste.com"))
                .isInstanceOf(RecursoNaoEncontradoException.class);

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void deveAtualizarStatusQuandoTransicaoEhValida() {
        AtualizarStatusRequest request = new AtualizarStatusRequest(StatusPedido.EM_PREPARO);
        PedidoResponse respostaEsperada = new PedidoResponse(10L, "Cliente Teste", "Rua Teste, 123", StatusPedido.EM_PREPARO, List.of(), null, null);

        when(pedidoRepository.findById(10L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(pedido)).thenReturn(pedido);
        when(pedidoMapper.paraResponse(pedido)).thenReturn(respostaEsperada);

        PedidoResponse resultado = pedidoService.atualizarStatus(10L, request);

        assertThat(resultado.status()).isEqualTo(StatusPedido.EM_PREPARO);
        verify(pedidoRepository, times(1)).save(pedido);
    }

    @Test
    void deveLancarExcecaoAoTentarTransicaoInvalidaDeStatus() {
        AtualizarStatusRequest request = new AtualizarStatusRequest(StatusPedido.ENTREGUE);
        when(pedidoRepository.findById(10L)).thenReturn(Optional.of(pedido));

        assertThatThrownBy(() -> pedidoService.atualizarStatus(10L, request))
                .isInstanceOf(TransicaoStatusInvalidaException.class);

        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoBuscarPedidoInexistente() {
        when(pedidoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pedidoService.buscarPorId(999L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void deveListarTodosOsPedidos() {
        PedidoResponse respostaEsperada = new PedidoResponse(10L, "Cliente Teste", "Rua Teste, 123", StatusPedido.RECEBIDO, List.of(), null, null);
        when(pedidoRepository.findAllByOrderByCriadoEmDesc()).thenReturn(List.of(pedido));
        when(pedidoMapper.paraResponse(pedido)).thenReturn(respostaEsperada);

        List<PedidoResponse> resultado = pedidoService.listarTodos();

        assertThat(resultado).hasSize(1).containsExactly(respostaEsperada);
    }
}
