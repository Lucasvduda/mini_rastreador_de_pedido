package com.minirastreador.pedidos.service;

import com.minirastreador.pedidos.entity.StatusPedido;
import com.minirastreador.pedidos.exception.TransicaoStatusInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StatusTransitionValidatorTest {

    private final StatusTransitionValidator validator = new StatusTransitionValidator();

    @ParameterizedTest(name = "{0} -> {1} deve ser permitido")
    @CsvSource({
            "RECEBIDO, EM_PREPARO",
            "RECEBIDO, CANCELADO",
            "EM_PREPARO, SAIU_PARA_ENTREGA",
            "EM_PREPARO, CANCELADO",
            "SAIU_PARA_ENTREGA, ENTREGUE",
            "SAIU_PARA_ENTREGA, CANCELADO"
    })
    void devePermitirTransicoesValidas(StatusPedido atual, StatusPedido novo) {
        assertThatCode(() -> validator.validar(atual, novo)).doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0} -> {1} deve ser rejeitado")
    @CsvSource({
            "RECEBIDO, ENTREGUE",
            "RECEBIDO, SAIU_PARA_ENTREGA",
            "EM_PREPARO, RECEBIDO",
            "ENTREGUE, RECEBIDO",
            "CANCELADO, EM_PREPARO"
    })
    void deveRejeitarTransicoesInvalidas(StatusPedido atual, StatusPedido novo) {
        assertThatThrownBy(() -> validator.validar(atual, novo))
                .isInstanceOf(TransicaoStatusInvalidaException.class);
    }

    @Test
    void devePermitirReenviarOMesmoStatus() {
        assertThatCode(() -> validator.validar(StatusPedido.EM_PREPARO, StatusPedido.EM_PREPARO))
                .doesNotThrowAnyException();
    }
}
