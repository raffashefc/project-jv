package com.elastech.emprestimos.exception;

// Vira 409: o pedido conflita com o estado atual (R1, R3, R4, R6, R9, R10).
public class ConflitoException extends RuntimeException {

    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
