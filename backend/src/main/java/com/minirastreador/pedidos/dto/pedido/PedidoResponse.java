package com.minirastreador.pedidos.dto.pedido;

import com.minirastreador.pedidos.entity.StatusPedido;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Representacao de um pedido devolvida pela API.
 */
public record PedidoResponse(
        Long id,
        String cliente,
        String enderecoEntrega,
        StatusPedido status,
        List<ItemPedidoResponse> itens,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
}
