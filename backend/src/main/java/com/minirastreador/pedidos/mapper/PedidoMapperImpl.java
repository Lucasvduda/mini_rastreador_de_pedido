package com.minirastreador.pedidos.mapper;

import com.minirastreador.pedidos.dto.pedido.CriarPedidoRequest;
import com.minirastreador.pedidos.dto.pedido.ItemPedidoRequest;
import com.minirastreador.pedidos.dto.pedido.ItemPedidoResponse;
import com.minirastreador.pedidos.dto.pedido.PedidoResponse;
import com.minirastreador.pedidos.entity.ItemPedido;
import com.minirastreador.pedidos.entity.Pedido;
import com.minirastreador.pedidos.entity.StatusPedido;
import com.minirastreador.pedidos.entity.Usuario;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PedidoMapperImpl implements PedidoMapper {

    @Override
    public Pedido paraEntidade(CriarPedidoRequest request, Usuario usuario) {
        Pedido pedido = Pedido.builder()
                .cliente(request.cliente())
                .enderecoEntrega(request.enderecoEntrega())
                .status(StatusPedido.RECEBIDO)
                .usuario(usuario)
                .build();

        for (ItemPedidoRequest itemRequest : request.itens()) {
            ItemPedido item = ItemPedido.builder()
                    .nomeProduto(itemRequest.nomeProduto())
                    .quantidade(itemRequest.quantidade())
                    .build();
            pedido.adicionarItem(item);
        }

        return pedido;
    }

    @Override
    public PedidoResponse paraResponse(Pedido pedido) {
        List<ItemPedidoResponse> itens = pedido.getItens().stream()
                .map(item -> new ItemPedidoResponse(item.getId(), item.getNomeProduto(), item.getQuantidade()))
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente(),
                pedido.getEnderecoEntrega(),
                pedido.getStatus(),
                itens,
                pedido.getCriadoEm(),
                pedido.getAtualizadoEm()
        );
    }
}
