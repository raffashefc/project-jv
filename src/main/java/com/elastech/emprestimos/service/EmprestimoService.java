package com.elastech.emprestimos.service;

import com.elastech.emprestimos.exception.NaoEncontradoException;
import com.elastech.emprestimos.model.Emprestimo;
import com.elastech.emprestimos.repository.ColaboradorRepository;
import com.elastech.emprestimos.repository.EmprestimoRepository;
import com.elastech.emprestimos.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmprestimoService {

    private final EmprestimoRepository repository;
    private final EquipamentoRepository equipamentoRepository;
    private final ColaboradorRepository colaboradorRepository;

    public EmprestimoService(EmprestimoRepository repository,
                             EquipamentoRepository equipamentoRepository,
                             ColaboradorRepository colaboradorRepository) {
        this.repository = repository;
        this.equipamentoRepository = equipamentoRepository;
        this.colaboradorRepository = colaboradorRepository;
    }

    public List<Emprestimo> listar() {
        return repository.findAll();
    }

    public Emprestimo buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Empréstimo não encontrado"));
    }

    public List<Emprestimo> listarDoColaborador(Long colaboradorId) {
        if (!colaboradorRepository.existsById(colaboradorId)) {
            throw new NaoEncontradoException("Colaborador não encontrado");
        }
        return repository.findByColaboradorId(colaboradorId);
    }

    public Emprestimo emprestar(Long equipamentoId, Long colaboradorId) {
        // 1. conferências ANTES de mudar qualquer coisa (o banco não confere os ids)
        if (!equipamentoRepository.existsById(equipamentoId)) {
            throw new NaoEncontradoException("Equipamento não encontrado");
        }
        if (!colaboradorRepository.existsById(colaboradorId)) {
            throw new NaoEncontradoException("Colaborador não encontrado");
        }
        LocalDate hoje = LocalDate.now();

        // 2. R5: as datas quem calcula é a entidade
        Emprestimo emprestimo = new Emprestimo(equipamentoId, colaboradorId, hoje);
        return repository.save(emprestimo);
    }
}
