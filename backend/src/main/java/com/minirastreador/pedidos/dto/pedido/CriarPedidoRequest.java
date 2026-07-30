package com.minirastreador.pedidos.dto.pedido;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Payload para criacao de um novo pedido.
 */
public record CriarPedidoRequest(

        @NotBlank(message = "O nome do cliente eh obrigatorio")
        String cliente,

        @NotBlank(message = "O endereco de entrega eh obrigatorio")
        String enderecoEntrega,

        @NotEmpty(message = "O pedido deve conter ao menos um item")
        @Valid
        List<ItemPedidoRequest> itens
) {
}
