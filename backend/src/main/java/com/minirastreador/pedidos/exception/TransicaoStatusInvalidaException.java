package com.minirastreador.pedidos.exception;

import com.minirastreador.pedidos.entity.StatusPedido;

/** Lancada quando se tenta mover um pedido para um status que nao eh permitido a partir do status atual. */
public class TransicaoStatusInvalidaException extends RuntimeException {
    public TransicaoStatusInvalidaException(StatusPedido atual, StatusPedido novo) {
        super("Nao eh possivel mudar o status de '%s' para '%s'".formatted(atual, novo));
    }
}
