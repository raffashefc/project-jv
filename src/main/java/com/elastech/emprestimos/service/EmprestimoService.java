package com.elastech.emprestimos.service;

import com.elastech.emprestimos.exception.ConflitoException;
import com.elastech.emprestimos.exception.NaoEncontradoException;
import com.elastech.emprestimos.model.Emprestimo;
import com.elastech.emprestimos.model.Equipamento;
import com.elastech.emprestimos.repository.ColaboradorRepository;
import com.elastech.emprestimos.repository.EmprestimoRepository;
import com.elastech.emprestimos.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    // R8: com ?atrasados=true, só os atrasados (Boolean.TRUE.equals evita NullPointerException)
    public List<Emprestimo> listar(Boolean atrasados) {
        if (Boolean.TRUE.equals(atrasados)) {
            return repository.findByDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(LocalDate.now());
        }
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

    @Transactional // mexe em duas tabelas: ou salva tudo, ou nada
    public Emprestimo emprestar(Long equipamentoId, Long colaboradorId) {
        // 1. conferências ANTES de mudar qualquer coisa (o banco não confere os ids)
        Equipamento equipamento = equipamentoRepository.findById(equipamentoId)
                .orElseThrow(() -> new NaoEncontradoException("Equipamento não encontrado"));
        if (!colaboradorRepository.existsById(colaboradorId)) {
            throw new NaoEncontradoException("Colaborador não encontrado");
        }
        // R10: quem está com empréstimo atrasado não pega outro
        LocalDate hoje = LocalDate.now();
        if (repository.existsByColaboradorIdAndDataDevolucaoIsNullAndDataPrevistaDevolucaoBefore(colaboradorId, hoje)) {
            throw new ConflitoException("Colaborador tem empréstimo atrasado");
        }

        // 2. as regras da entidade: R4 no equipamento, R5 nas datas
        equipamento.emprestar();
        Emprestimo emprestimo = new Emprestimo(equipamentoId, colaboradorId, hoje);

        // 3. salva os dois
        equipamentoRepository.save(equipamento);
        return repository.save(emprestimo);
    }

    @Transactional
    public Emprestimo devolver(Long id) {
        Emprestimo emprestimo = buscar(id);
        emprestimo.devolver(LocalDate.now()); // R6 e a data da R7

        Equipamento equipamento = equipamentoRepository.findById(emprestimo.getEquipamentoId())
                .orElseThrow(() -> new NaoEncontradoException("Equipamento não encontrado"));
        equipamento.devolver();               // R7: volta a ficar disponível

        equipamentoRepository.save(equipamento);
        return repository.save(emprestimo);
    }
}
