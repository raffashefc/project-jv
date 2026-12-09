package com.elastech.emprestimos.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:emprestimos-teste")
@AutoConfigureMockMvc
class EmprestimoControllerTest {

    @Autowired
    private MockMvc mvc;

    // cria pelo POST e devolve o id que o banco gerou
    private Long criar(String rota, String json) throws Exception {
        String resposta = mvc.perform(post(rota).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    @Test
    void emprestarEDevolverDa201E200() throws Exception {
        Long equipamento = criar("/equipamentos",
                "{\"patrimonio\": \"EM-T1\", \"nome\": \"Notebook\", \"tipo\": \"NOTEBOOK\"}");
        Long pessoa = criar("/colaboradores",
                "{\"nome\": \"Bia\", \"email\": \"bia.teste1@empresa.com\", \"cargo\": \"Dev\"}");

        String resposta = mvc.perform(post("/emprestimos")
                        .param("equipamentoId", equipamento.toString())
                        .param("colaboradorId", pessoa.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.atrasado").value(false))
                .andReturn().getResponse().getContentAsString();
        Long emprestimo = ((Number) JsonPath.read(resposta, "$.id")).longValue();

        mvc.perform(get("/equipamentos/" + equipamento))
                .andExpect(jsonPath("$.disponivel").value(false));

        mvc.perform(put("/emprestimos/" + emprestimo + "/devolucao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dataDevolucao").isNotEmpty());

        mvc.perform(get("/equipamentos/" + equipamento))
                .andExpect(jsonPath("$.disponivel").value(true));
    }

    @Test
    void emprestarEquipamentoJaEmprestadoDa409() throws Exception {
        Long equipamento = criar("/equipamentos",
                "{\"patrimonio\": \"EM-T2\", \"nome\": \"Headset\", \"tipo\": \"HEADSET\"}");
        Long pessoa = criar("/colaboradores",
                "{\"nome\": \"Cris\", \"email\": \"cris.teste2@empresa.com\"}");

        mvc.perform(post("/emprestimos")
                        .param("equipamentoId", equipamento.toString())
                        .param("colaboradorId", pessoa.toString()))
                .andExpect(status().isCreated());

        mvc.perform(post("/emprestimos")
                        .param("equipamentoId", equipamento.toString())
                        .param("colaboradorId", pessoa.toString()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Equipamento indisponível"));
    }

    @Test
    void colaboradorQueNaoExisteDa404EOEquipamentoContinuaDisponivel() throws Exception {
        Long equipamento = criar("/equipamentos",
                "{\"patrimonio\": \"EM-T3\", \"nome\": \"Monitor\", \"tipo\": \"MONITOR\"}");

        mvc.perform(post("/emprestimos")
                        .param("equipamentoId", equipamento.toString())
                        .param("colaboradorId", "9999"))
                .andExpect(status().isNotFound());

        mvc.perform(get("/equipamentos/" + equipamento))
                .andExpect(jsonPath("$.disponivel").value(true));
    }
}
