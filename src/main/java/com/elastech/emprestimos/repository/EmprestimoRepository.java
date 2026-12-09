package com.elastech.emprestimos.repository;

import com.elastech.emprestimos.model.Emprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// O Spring monta a consulta SQL a partir do nome de cada método.
public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // histórico da pessoa
    List<Emprestimo> findByColaboradorId(Long colaboradorId);
}
