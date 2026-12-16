package br.com.ebac.modulo25;
public class TipoChaveNaoEncontradaException extends RuntimeException {
    public TipoChaveNaoEncontradaException(String message) { super(message); }
    public TipoChaveNaoEncontradaException(String message, Throwable cause) { super(message, cause); }
}
