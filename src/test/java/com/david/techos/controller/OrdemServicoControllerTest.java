package com.david.techos.controller;

import com.david.techos.exception.NaoEncontradoException;
import com.david.techos.exception.RegraNegocioException;
import com.david.techos.model.Cliente;
import com.david.techos.model.OrdemServico;
import com.david.techos.model.Prioridade;
import com.david.techos.model.StatusOrdem;
import com.david.techos.service.OrdemServicoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrdemServicoController.class)
class OrdemServicoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrdemServicoService service;

    private OrdemServico ordemAberta() {
        Cliente cliente = new Cliente();
        cliente.setNome("David");

        OrdemServico ordem = new OrdemServico();
        ordem.setCliente(cliente);
        ordem.setEquipamento("Notebook Dell");
        ordem.setDescricao("Nao liga");
        ordem.setStatus(StatusOrdem.ABERTA);
        ordem.setPrioridade(Prioridade.ALTA);
        ordem.setDataAbertura(LocalDateTime.now());
        return ordem;
    }

    @Test
    void criaOrdemERetorna201() throws Exception {
        when(service.criar(any())).thenReturn(ordemAberta());

        mockMvc.perform(post("/ordens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":1,\"equipamento\":\"Notebook Dell\","
                                + "\"descricao\":\"Nao liga\",\"prioridade\":\"ALTA\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andExpect(jsonPath("$.clienteNome").value("David"));
    }

    @Test
    void dadosInvalidosRetornam400() throws Exception {
        mockMvc.perform(post("/ordens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void ordemInexistenteRetorna404() throws Exception {
        when(service.buscar(999L))
                .thenThrow(new NaoEncontradoException("Ordem 999 não encontrada"));

        mockMvc.perform(get("/ordens/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Ordem 999 não encontrada"));
    }

    @Test
    void transicaoInvalidaRetorna422() throws Exception {
        when(service.mudarStatus(eq(1L), eq(StatusOrdem.ABERTA)))
                .thenThrow(new RegraNegocioException("Transição inválida: CONCLUIDA -> ABERTA"));

        mockMvc.perform(patch("/ordens/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ABERTA\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Transição inválida: CONCLUIDA -> ABERTA"));
    }

    @Test
    void statusForaDoEnumRetorna400() throws Exception {
        mockMvc.perform(patch("/ordens/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"XYZ\"}"))
                .andExpect(status().isBadRequest());
    }
}