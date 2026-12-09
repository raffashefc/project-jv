package com.elastech.emprestimos.model;

import com.elastech.emprestimos.exception.ConflitoException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Emprestimo {

    // número com significado no negócio ganha nome (nada de 14 solto no código)
    private static final int DIAS_DE_EMPRESTIMO = 14;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long equipamentoId;   // vira a coluna EQUIPAMENTO_ID
    private Long colaboradorId;   // vira a coluna COLABORADOR_ID

    private LocalDate dataEmprestimo;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao; // fica null até o equipamento voltar

    // o JPA exige: não apaguem
    public Emprestimo() {
    }

    // R5: guarda os ids, empresta hoje, prevê hoje + 14
    public Emprestimo(Long equipamentoId, Long colaboradorId, LocalDate hoje) {
        this.equipamentoId = equipamentoId;
        this.colaboradorId = colaboradorId;
        this.dataEmprestimo = hoje;
        this.dataPrevistaDevolucao = hoje.plusDays(DIAS_DE_EMPRESTIMO);
    }

    // R6 (não devolve duas vezes) e a data da R7
    public void devolver(LocalDate data) {
        if (dataDevolucao != null) {
            throw new ConflitoException("Empréstimo já devolvido");
        }
        dataDevolucao = data;
    }

    // R8: atrasado = ainda não voltou E o prazo já passou (no dia do prazo ainda dá tempo)
    public boolean estaAtrasadoEm(LocalDate data) {
        return dataDevolucao == null && dataPrevistaDevolucao.isBefore(data);
    }

    // aparece no JSON como "atrasado", sem coluna no banco
    public boolean isAtrasado() {
        return estaAtrasadoEm(LocalDate.now());
    }

    // só getters: as datas mudam apenas pelos métodos acima
    public Long getId() {
        return id;
    }

    public Long getEquipamentoId() {
        return equipamentoId;
    }

    public Long getColaboradorId() {
        return colaboradorId;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }
}
