package com.elastech.emprestimos.repository;

import com.elastech.emprestimos.model.Colaborador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColaboradorRepository extends JpaRepository<Colaborador, Long> {

    // R3
    boolean existsByEmail(String email);
}
