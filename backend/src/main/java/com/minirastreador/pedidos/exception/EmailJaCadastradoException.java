package com.minirastreador.pedidos.exception;

/** Lancada ao tentar cadastrar um usuario com um e-mail ja existente. */
public class EmailJaCadastradoException extends RuntimeException {
    public EmailJaCadastradoException(String email) {
        super("Ja existe um usuario cadastrado com o e-mail '%s'".formatted(email));
    }
}
