package com.minirastreador.pedidos.service;

import com.minirastreador.pedidos.entity.StatusPedido;
import com.minirastreador.pedidos.exception.TransicaoStatusInvalidaException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Garante que um pedido so avance por transicoes de status coerentes com o
 * fluxo real de um delivery, por exemplo: impede voltar um pedido
 * {@code ENTREGUE} para {@code RECEBIDO}, ou reativar um pedido
 * {@code CANCELADO}.
 *
 * <p>Isolar essa regra em uma classe propria (em vez de um "if/else" dentro
 * do service) deixa a regra facil de testar isoladamente e de estender caso
 * o fluxo de status mude no futuro (Open/Closed Principle).</p>
 */
@Component
public class StatusTransitionValidator {

    private static final Map<StatusPedido, Set<StatusPedido>> TRANSICOES_PERMITIDAS = new EnumMap<>(StatusPedido.class);

    static {
        TRANSICOES_PERMITIDAS.put(StatusPedido.RECEBIDO, EnumSet.of(StatusPedido.EM_PREPARO, StatusPedido.CANCELADO));
        TRANSICOES_PERMITIDAS.put(StatusPedido.EM_PREPARO, EnumSet.of(StatusPedido.SAIU_PARA_ENTREGA, StatusPedido.CANCELADO));
        TRANSICOES_PERMITIDAS.put(StatusPedido.SAIU_PARA_ENTREGA, EnumSet.of(StatusPedido.ENTREGUE, StatusPedido.CANCELADO));
        TRANSICOES_PERMITIDAS.put(StatusPedido.ENTREGUE, EnumSet.noneOf(StatusPedido.class));
        TRANSICOES_PERMITIDAS.put(StatusPedido.CANCELADO, EnumSet.noneOf(StatusPedido.class));
    }

    /**
     * Valida se a transicao de {@code atual} para {@code novo} eh permitida.
     *
     * @throws TransicaoStatusInvalidaException caso a transicao nao seja permitida
     */
    public void validar(StatusPedido atual, StatusPedido novo) {
        if (atual == novo) {
            return; // idempotente: reenviar o mesmo status nao eh um erro
        }

        Set<StatusPedido> permitidos = TRANSICOES_PERMITIDAS.getOrDefault(atual, Set.of());
        if (!permitidos.contains(novo)) {
            throw new TransicaoStatusInvalidaException(atual, novo);
        }
    }
}
