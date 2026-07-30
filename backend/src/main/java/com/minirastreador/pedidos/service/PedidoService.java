package com.minirastreador.pedidos.service;

import com.minirastreador.pedidos.dto.pedido.AtualizarStatusRequest;
import com.minirastreador.pedidos.dto.pedido.CriarPedidoRequest;
import com.minirastreador.pedidos.dto.pedido.PedidoResponse;

import java.util.List;

/**
 * Regras de negocio relacionadas ao ciclo de vida dos pedidos.
 */
public interface PedidoService {

    PedidoResponse criar(CriarPedidoRequest request, String emailUsuarioAutenticado);

    PedidoResponse atualizarStatus(Long id, AtualizarStatusRequest request);

    List<PedidoResponse> listarTodos();

    PedidoResponse buscarPorId(Long id);
}
