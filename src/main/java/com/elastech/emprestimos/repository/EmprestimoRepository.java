package com.elastech.emprestimos.repository;

import com.elastech.emprestimos.model.Emprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

// O Spring monta a consulta SQL a partir do nome de cada método.
public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // histórico da pessoa
    List<Emprestimo> findByColaboradorId(Long colaboradorId);

    // R9: o equipamento já teve algum empréstimo?
    boolean existsByEquipamentoId(Long equipamentoId);

    // R8 (filtro): não devolvidos com prazo antes da data
    List<Emprestimo> findByDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(LocalDate data);

    // R10: essa pessoa tem algum empréstimo atrasado?
    boolean existsByColaboradorIdAndDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(Long colaboradorId, LocalDate data);
}
