package com.elastech.emprestimos.exception;

// Vira 404: equipamento, colaborador ou empréstimo que não existe.
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
