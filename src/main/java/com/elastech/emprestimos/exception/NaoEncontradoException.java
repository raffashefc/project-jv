package com.elastech.emprestimos.exception;

// Equipamento, colaborador ou empréstimo que não existe.
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
