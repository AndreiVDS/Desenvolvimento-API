package com.andrei.tarefas_api.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/** Envelope de paginação estável (não expõe a estrutura interna do Page do Spring). */
public record PaginaResponse<T>(List<T> conteudo, int pagina, int tamanho, long totalItens, int totalPaginas) {

    public static <T> PaginaResponse<T> from(Page<T> page) {
        return new PaginaResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
