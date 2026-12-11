package com.andrei.tarefas_api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

    /** Filtros opcionais: parâmetro null = não filtra por ele. */
    @Query("""
            select t from Tarefa t
            where (:responsavel is null or lower(t.responsavel) like lower(concat('%', :responsavel, '%')))
              and (:concluida is null or t.concluida = :concluida)
            """)
    Page<Tarefa> buscar(@Param("responsavel") String responsavel,
                        @Param("concluida") Boolean concluida,
                        Pageable pageable);
}
