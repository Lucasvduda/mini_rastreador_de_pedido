package com.minirastreador.pedidos.service.impl;

import com.minirastreador.pedidos.dto.pedido.AtualizarStatusRequest;
import com.minirastreador.pedidos.dto.pedido.CriarPedidoRequest;
import com.minirastreador.pedidos.dto.pedido.PedidoResponse;
import com.minirastreador.pedidos.entity.Pedido;
import com.minirastreador.pedidos.entity.Usuario;
import com.minirastreador.pedidos.exception.RecursoNaoEncontradoException;
import com.minirastreador.pedidos.mapper.PedidoMapper;
import com.minirastreador.pedidos.repository.PedidoRepository;
import com.minirastreador.pedidos.repository.UsuarioRepository;
import com.minirastreador.pedidos.service.PedidoService;
import com.minirastreador.pedidos.service.StatusTransitionValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementacao das regras de negocio de pedidos.
 *
 * <p>Toda a logica de conversao entidade/DTO fica delegada ao {@link PedidoMapper}
 * e a validacao de transicao de status ao {@link StatusTransitionValidator},
 * mantendo esta classe focada em orquestrar o caso de uso (Single Responsibility).</p>
 */
@Service
@Transactional
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoMapper pedidoMapper;
    private final StatusTransitionValidator statusTransitionValidator;

    public PedidoServiceImpl(
            PedidoRepository pedidoRepository,
            UsuarioRepository usuarioRepository,
            PedidoMapper pedidoMapper,
            StatusTransitionValidator statusTransitionValidator
    ) {
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
        this.pedidoMapper = pedidoMapper;
        this.statusTransitionValidator = statusTransitionValidator;
    }

    @Override
    public PedidoResponse criar(CriarPedidoRequest request, String emailUsuarioAutenticado) {
        Usuario usuario = usuarioRepository.findByEmail(emailUsuarioAutenticado)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuario autenticado nao encontrado: " + emailUsuarioAutenticado));

        Pedido pedido = pedidoMapper.paraEntidade(request, usuario);
        Pedido salvo = pedidoRepository.save(pedido);
        return pedidoMapper.paraResponse(salvo);
    }

    @Override
    public PedidoResponse atualizarStatus(Long id, AtualizarStatusRequest request) {
        Pedido pedido = buscarEntidadePorId(id);

        statusTransitionValidator.validar(pedido.getStatus(), request.status());
        pedido.setStatus(request.status());

        Pedido atualizado = pedidoRepository.save(pedido);
        return pedidoMapper.paraResponse(atualizado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAllByOrderByCriadoEmDesc().stream()
                .map(pedidoMapper::paraResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {
        return pedidoMapper.paraResponse(buscarEntidadePorId(id));
    }

    private Pedido buscarEntidadePorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido nao encontrado com id: " + id));
    }
}
