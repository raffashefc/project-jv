package com.elastech.emprestimos.model;

import com.elastech.emprestimos.exception.ConflitoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// JUnit puro: sem Spring, sem banco. Prepara, executa, confere.
class EquipamentoTest {

    @Test
    void emprestarEquipamentoDisponivelDeixaIndisponivel() {
        Equipamento equipamento = new Equipamento();

        equipamento.emprestar();

        assertFalse(equipamento.isDisponivel());
    }

    @Test
    void naoEmprestaEquipamentoIndisponivel() {
        Equipamento equipamento = new Equipamento();
        equipamento.emprestar();

        assertThrows(ConflitoException.class, () -> equipamento.emprestar());
    }

    @Test
    void devolverDeixaDisponivel() {
        Equipamento equipamento = new Equipamento();
        equipamento.emprestar();

        equipamento.devolver();

        assertTrue(equipamento.isDisponivel());
    }
}
