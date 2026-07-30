package com.minirastreador.pedidos.mapper;

import com.minirastreador.pedidos.dto.pedido.CriarPedidoRequest;
import com.minirastreador.pedidos.dto.pedido.PedidoResponse;
import com.minirastreador.pedidos.entity.Pedido;
import com.minirastreador.pedidos.entity.Usuario;

/**
 * Contrato de conversao entre entidades {@link Pedido} e seus DTOs.
 *
 * <p>Manter esse contrato como interface (em vez de metodos estaticos
 * espalhados) permite substituir a implementacao (ex: por uma baseada em
 * MapStruct) sem impactar quem consome o mapeador (Dependency Inversion).</p>
 */
public interface PedidoMapper {

    Pedido paraEntidade(CriarPedidoRequest request, Usuario usuario);

    PedidoResponse paraResponse(Pedido pedido);
}
