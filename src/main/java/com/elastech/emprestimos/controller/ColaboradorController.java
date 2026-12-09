package com.elastech.emprestimos.controller;

import com.elastech.emprestimos.model.Colaborador;
import com.elastech.emprestimos.model.Emprestimo;
import com.elastech.emprestimos.service.ColaboradorService;
import com.elastech.emprestimos.service.EmprestimoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/colaboradores")
public class ColaboradorController {

    private final ColaboradorService service;
    // a rota do histórico começa com /colaboradores, mas quem sabe buscar empréstimos é o EmprestimoService
    private final EmprestimoService emprestimoService;

    public ColaboradorController(ColaboradorService service, EmprestimoService emprestimoService) {
        this.service = service;
        this.emprestimoService = emprestimoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Colaborador cadastrar(@RequestBody @Valid Colaborador colaborador) {
        return service.cadastrar(colaborador);
    }

    @GetMapping
    public List<Colaborador> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Colaborador buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @GetMapping("/{id}/emprestimos")
    public List<Emprestimo> historico(@PathVariable Long id) {
        return emprestimoService.listarDoColaborador(id);
    }
}
