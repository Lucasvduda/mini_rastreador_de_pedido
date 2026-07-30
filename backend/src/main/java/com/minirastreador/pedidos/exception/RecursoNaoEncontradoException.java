package com.minirastreador.pedidos.exception;

/** Lancada quando um recurso (ex: pedido) buscado por ID nao existe. */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
