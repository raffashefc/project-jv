package com.elastech.emprestimos.service;

import com.elastech.emprestimos.exception.ConflitoException;
import com.elastech.emprestimos.exception.NaoEncontradoException;
import com.elastech.emprestimos.model.Equipamento;
import com.elastech.emprestimos.model.TipoEquipamento;
import com.elastech.emprestimos.repository.EmprestimoRepository;
import com.elastech.emprestimos.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipamentoService {

    private final EquipamentoRepository repository;
    private final EmprestimoRepository emprestimoRepository; // usado na R9

    public EquipamentoService(EquipamentoRepository repository, EmprestimoRepository emprestimoRepository) {
        this.repository = repository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public List<Equipamento> listar(TipoEquipamento tipo, Boolean disponivel) {
        if (tipo != null && disponivel != null) {
            return repository.findByTipoAndDisponivel(tipo, disponivel);
        }
        if (tipo != null) {
            return repository.findByTipo(tipo);
        }
        if (disponivel != null) {
            return repository.findByDisponivel(disponivel);
        }
        return repository.findAll();
    }

    public Equipamento buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Equipamento não encontrado"));
    }

    public Equipamento cadastrar(Equipamento equipamento) {
        // R1: patrimônio não se repete
        if (repository.existsByPatrimonio(equipamento.getPatrimonio())) {
            throw new ConflitoException("Patrimônio já cadastrado");
        }
        equipamento.setId(null);         // o id quem gera é o banco
        equipamento.setDisponivel(true); // R2: nasce disponível, mesmo que o JSON mande false
        return repository.save(equipamento);
    }

    public Equipamento atualizar(Long id, Equipamento dados) {
        // busca no banco e copia SÓ nome e tipo: patrimônio e disponível ficam como estão
        Equipamento existente = buscar(id);
        existente.setNome(dados.getNome());
        existente.setTipo(dados.getTipo());
        return repository.save(existente);
    }

    public void remover(Long id) {
        Equipamento equipamento = buscar(id);
        // R9: quem tem histórico não sai
        if (emprestimoRepository.existsByEquipamentoId(id)) {
            throw new ConflitoException("Equipamento tem empréstimos registrados");
        }
        repository.delete(equipamento);
    }
}
