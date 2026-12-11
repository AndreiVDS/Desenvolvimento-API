package com.andrei.tarefas_api;

import com.andrei.tarefas_api.dto.PaginaResponse;
import com.andrei.tarefas_api.dto.TarefaResponse;
import com.andrei.tarefas_api.exception.TarefaNotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TarefaController.class)
class TarefaControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper json;

    @MockitoBean
    TarefaService service;

    @Test
    void lista_devolve_200_com_as_tarefas() throws Exception {
        when(service.listar(eq("andrei"), eq(false), any())).thenReturn(new PaginaResponse<>(
                List.of(resposta(1L, "Relatório", false)), 0, 20, 1, 1));

        mvc.perform(get("/tarefas").param("responsavel", "andrei").param("concluida", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo[0].id").value(1))
                .andExpect(jsonPath("$.conteudo[0].nome").value("Relatório"))
                .andExpect(jsonPath("$.totalItens").value(1));
    }

    @Test
    void buscar_inexistente_devolve_404() throws Exception {
        when(service.buscar(99L)).thenThrow(new TarefaNotFoundException(99L));

        mvc.perform(get("/tarefas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Tarefa 99 não encontrada"));
    }

    @Test
    void criar_valido_devolve_201_com_location() throws Exception {
        var body = Map.of("nome", "Deploy", "dataEntrega", LocalDate.now().plusDays(1).toString(),
                "responsavel", "Andrei");
        when(service.criar(any())).thenReturn(
                resposta(10L, "Deploy", false));

        mvc.perform(post("/tarefas").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/tarefas/10")))
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void criar_sem_nome_devolve_400_com_erros_de_campo() throws Exception {
        var body = Map.of("dataEntrega", LocalDate.now().plusDays(1).toString(), "responsavel", "Andrei");

        mvc.perform(post("/tarefas").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nome").exists());

        verify(service, never()).criar(any());
    }

    @Test
    void concluir_devolve_200_com_a_tarefa_concluida() throws Exception {
        when(service.concluir(5L)).thenReturn(resposta(5L, "Deploy", true));

        mvc.perform(patch("/tarefas/5/concluir"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.concluida").value(true));
    }

    @Test
    void alterar_tarefa_concluida_devolve_409() throws Exception {
        var body = Map.of("nome", "Novo", "dataEntrega", LocalDate.now().plusDays(1).toString(),
                "responsavel", "Andrei");
        when(service.atualizar(eq(5L), any()))
                .thenThrow(new IllegalStateException("Tarefa 5 já foi concluída e não pode ser alterada"));

        mvc.perform(put("/tarefas/5").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Tarefa 5 já foi concluída e não pode ser alterada"));
    }

    private static TarefaResponse resposta(Long id, String nome, boolean concluida) {
        return new TarefaResponse(id, nome, LocalDate.now().plusDays(1), "Andrei", concluida, LocalDateTime.now());
    }

    @Test
    void deletar_devolve_204() throws Exception {
        mvc.perform(delete("/tarefas/1"))
                .andExpect(status().isNoContent());
        verify(service).deletar(eq(1L));
    }
}
