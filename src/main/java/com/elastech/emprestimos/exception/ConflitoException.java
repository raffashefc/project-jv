package com.elastech.emprestimos.exception;

// O pedido conflita com o estado atual: alguma regra de negócio não deixa.
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
