package com.minirastreador.pedidos.dto.pedido;

public record ItemPedidoResponse(
        Long id,
        String nomeProduto,
        Integer quantidade
) {
}
