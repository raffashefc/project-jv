package com.elastech.emprestimos.service;

import com.elastech.emprestimos.exception.NaoEncontradoException;
import com.elastech.emprestimos.model.Colaborador;
import com.elastech.emprestimos.repository.ColaboradorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ColaboradorService {

    private final ColaboradorRepository repository;

    public ColaboradorService(ColaboradorRepository repository) {
        this.repository = repository;
    }

    public List<Colaborador> listar() {
        return repository.findAll();
    }

    public Colaborador buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Colaborador não encontrado"));
    }

    public Colaborador cadastrar(Colaborador colaborador) {
        colaborador.setId(null);
        return repository.save(colaborador);
    }
}
