package com.elastech.emprestimos.service;

import com.elastech.emprestimos.exception.NaoEncontradoException;
import com.elastech.emprestimos.model.Emprestimo;
import com.elastech.emprestimos.repository.ColaboradorRepository;
import com.elastech.emprestimos.repository.EmprestimoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmprestimoService {

    private final EmprestimoRepository repository;
    private final ColaboradorRepository colaboradorRepository;

    public EmprestimoService(EmprestimoRepository repository,
                             ColaboradorRepository colaboradorRepository) {
        this.repository = repository;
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
}
