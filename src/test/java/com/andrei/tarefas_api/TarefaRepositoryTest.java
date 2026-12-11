package com.andrei.tarefas_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TarefaRepositoryTest {

    @Autowired
    TarefaRepository repository;

    @Test
    void salva_e_recupera_por_id() {
        Tarefa salva = repository.save(new Tarefa("Escrever docs", LocalDate.now().plusDays(2), "Andrei"));

        assertThat(salva.getId()).isNotNull();
        assertThat(repository.findById(salva.getId()))
                .get()
                .satisfies(t -> assertThat(t.getNome()).isEqualTo("Escrever docs"));
    }

    @Test
    void existsById_reflete_a_remocao() {
        Tarefa salva = repository.save(new Tarefa("Temp", LocalDate.now(), "Andrei"));
        assertThat(repository.existsById(salva.getId())).isTrue();

        repository.deleteById(salva.getId());
        assertThat(repository.existsById(salva.getId())).isFalse();
    }

    @Test
    void buscar_filtra_por_responsavel_e_situacao() {
        repository.save(new Tarefa("A", LocalDate.now(), "Andrei Silveira"));
        Tarefa feita = new Tarefa("B", LocalDate.now(), "Andrei Silveira");
        feita.concluir();
        repository.save(feita);
        repository.save(new Tarefa("C", LocalDate.now(), "Maria"));

        var abertasDoAndrei = repository.buscar("andrei", false, PageRequest.of(0, 10));

        assertThat(abertasDoAndrei.getContent()).extracting(Tarefa::getNome).containsExactly("A");
        assertThat(repository.buscar(null, null, PageRequest.of(0, 10)).getTotalElements()).isEqualTo(3);
    }
}
