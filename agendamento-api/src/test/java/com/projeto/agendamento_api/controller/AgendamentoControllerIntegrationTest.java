package com.projeto.agendamento_api.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Teste de ponta a ponta (HTTP + service + JPA) usando H2 em memória
@SpringBootTest
@AutoConfigureMockMvc
class AgendamentoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void fluxoCompleto_criaClienteAgendaEExportaIcs() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"João Silva\",\"telefone\":\"11 99999-8888\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/agendamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataHora\":\"2099-12-25T14:00:00\",\"observacao\":\"Corte\",\"idCliente\":1}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/agendamentos/1/exportar"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=agendamento.ics"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("DTSTART:20991225T140000")));
    }

    @Test
    void agendarComDadosInvalidos_retorna400() throws Exception {
        mockMvc.perform(post("/agendamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"observacao\":\"sem data e sem cliente\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void agendarParaClienteInexistente_retorna404() throws Exception {
        mockMvc.perform(post("/agendamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dataHora\":\"2099-12-25T14:00:00\",\"observacao\":\"Corte\",\"idCliente\":9999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void criarClienteSemNome_retorna400() throws Exception {
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"telefone\":\"11 99999-8888\"}"))
                .andExpect(status().isBadRequest());
    }
}
