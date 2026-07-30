package com.minirastreador.pedidos.entity;

/**
 * Representa o ciclo de vida de um pedido dentro do sistema.
 *
 * <p>A ordem declarada aqui tambem eh usada como referencia para o fluxo
 * "feliz" de progressao do pedido (ver {@link com.minirastreador.pedidos.service.StatusTransitionValidator}).</p>
 */
public enum StatusPedido {
    RECEBIDO,
    EM_PREPARO,
    SAIU_PARA_ENTREGA,
    ENTREGUE,
    CANCELADO
}
