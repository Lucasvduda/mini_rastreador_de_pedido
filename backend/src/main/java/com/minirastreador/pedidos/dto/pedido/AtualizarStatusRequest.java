package com.minirastreador.pedidos.dto.pedido;

import com.minirastreador.pedidos.entity.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(

        @NotNull(message = "O status eh obrigatorio")
        StatusPedido status
) {
}
