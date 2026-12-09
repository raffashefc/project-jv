package com.elastech.emprestimos.model;

import com.elastech.emprestimos.exception.ConflitoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// O "hoje" é escolhido no teste: por isso os métodos recebem a data em vez de usar LocalDate.now().
class EmprestimoTest {

    private static LocalDate dia(int mes, int dia) {
        return LocalDate.of(2026, mes, dia);
    }

    @Test
    void criarGuardaAsDatasComPrazoDe14Dias() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, dia(11, 14));

        assertEquals(dia(11, 14), emprestimo.getDataEmprestimo());
        assertEquals(dia(11, 28), emprestimo.getDataPrevistaDevolucao());
    }

    @Test
    void devolverEmprestimoAbertoGuardaADataDeDevolucao() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, dia(11, 14));

        emprestimo.devolver(dia(11, 20));

        assertEquals(dia(11, 20), emprestimo.getDataDevolucao());
    }

    @Test
    void naoDevolveDuasVezes() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, dia(11, 14));
        emprestimo.devolver(dia(11, 20));

        assertThrows(ConflitoException.class, () -> emprestimo.devolver(dia(11, 21)));
    }

    @Test
    void naoDevolvidoComPrazoVencidoEstaAtrasado() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, dia(10, 27)); // prazo 10/11

        assertTrue(emprestimo.estaAtrasadoEm(dia(11, 14)));
    }

    @Test
    void naoDevolvidoDentroDoPrazoNaoEstaAtrasado() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, dia(11, 6)); // prazo 20/11

        assertFalse(emprestimo.estaAtrasadoEm(dia(11, 14)));
    }

    @Test
    void devolvidoNaoEstaAtrasadoMesmoComPrazoVencido() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, dia(10, 27)); // prazo 10/11
        emprestimo.devolver(dia(11, 12));

        assertFalse(emprestimo.estaAtrasadoEm(dia(11, 14)));
    }

    @Test
    void noDiaDoPrazoAindaNaoEstaAtrasado() {
        Emprestimo emprestimo = new Emprestimo(1L, 1L, dia(10, 31)); // prazo 14/11

        assertFalse(emprestimo.estaAtrasadoEm(dia(11, 14)));
    }
}
