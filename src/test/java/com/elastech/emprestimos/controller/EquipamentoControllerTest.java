package com.elastech.emprestimos.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Teste de integração: sobe a aplicação inteira (banco em memória só pro teste)
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:equipamentos-teste")
@AutoConfigureMockMvc
class EquipamentoControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void cadastrarEquipamentoDa201ENasceDisponivel() throws Exception {
        mvc.perform(post("/equipamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patrimonio": "EQ-T1", "nome": "Monitor LG", "tipo": "MONITOR", "disponivel": false}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.disponivel").value(true));
    }

    @Test
    void patrimonioRepetidoDa409() throws Exception {
        String corpo = """
                {"patrimonio": "EQ-T2", "nome": "Notebook Dell", "tipo": "NOTEBOOK"}
                """;
        mvc.perform(post("/equipamentos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated());
        mvc.perform(post("/equipamentos").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Patrimônio já cadastrado"));
    }

    @Test
    void buscarEquipamentoQueNaoExisteDa404() throws Exception {
        mvc.perform(get("/equipamentos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Equipamento não encontrado"));
    }

    @Test
    void cadastroSemNomeDa400ComOsCampos() throws Exception {
        mvc.perform(post("/equipamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"patrimonio": "EQ-T3", "tipo": "HEADSET"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0]").value("nome: O nome é obrigatório"));
    }
}
