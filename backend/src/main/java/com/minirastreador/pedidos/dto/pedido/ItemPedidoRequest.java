package com.minirastreador.pedidos.dto.pedido;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ItemPedidoRequest(

        @NotBlank(message = "O nome do produto eh obrigatorio")
        String nomeProduto,

        @NotNull(message = "A quantidade eh obrigatoria")
        @Min(value = 1, message = "A quantidade deve ser no minimo 1")
        Integer quantidade
) {
}
