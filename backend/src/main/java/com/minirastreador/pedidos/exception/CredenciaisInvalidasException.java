package com.minirastreador.pedidos.exception;

/** Lancada quando o e-mail ou a senha informados no login estao incorretos. */
public class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException() {
        super("E-mail ou senha invalidos");
    }
}
