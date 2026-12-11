package com.andrei.tarefas_api;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(name = "tarefas")
public class Tarefa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(name = "data_entrega", nullable = false)
    private LocalDate dataEntrega;

    @Column(nullable = false, length = 120)
    private String responsavel;

    @Column(nullable = false)
    private boolean concluida;

    @Column(name = "criada_em", nullable = false, updatable = false)
    private LocalDateTime criadaEm;

    protected Tarefa() {
        // exigido pelo JPA
    }

    public Tarefa(String nome, LocalDate dataEntrega, String responsavel) {
        this.nome = nome;
        this.dataEntrega = dataEntrega;
        this.responsavel = responsavel;
    }

    @PrePersist
    void aoCriar() {
        criadaEm = LocalDateTime.now();
    }

    /** Regra de negócio fica na entidade: só dá para atualizar os dados de uma tarefa aberta. */
    public void atualizar(String nome, LocalDate dataEntrega, String responsavel) {
        if (concluida) {
            throw new IllegalStateException("Tarefa " + id + " já foi concluída e não pode ser alterada");
        }
        this.nome = nome;
        this.dataEntrega = dataEntrega;
        this.responsavel = responsavel;
    }

    public void concluir() {
        this.concluida = true;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public LocalDate getDataEntrega() { return dataEntrega; }
    public String getResponsavel() { return responsavel; }
    public boolean isConcluida() { return concluida; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
}
