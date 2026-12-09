package com.elastech.emprestimos.repository;

import com.elastech.emprestimos.model.Equipamento;
import com.elastech.emprestimos.model.TipoEquipamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    // filtros da listagem: por tipo, por disponibilidade ou pelos dois
    List<Equipamento> findByTipo(TipoEquipamento tipo);

    List<Equipamento> findByDisponivel(boolean disponivel);

    List<Equipamento> findByTipoAndDisponivel(TipoEquipamento tipo, boolean disponivel);

    // R1
    boolean existsByPatrimonio(String patrimonio);
}
