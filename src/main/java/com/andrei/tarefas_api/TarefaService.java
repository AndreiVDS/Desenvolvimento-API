package com.andrei.tarefas_api;

import com.andrei.tarefas_api.dto.PaginaResponse;
import com.andrei.tarefas_api.dto.TarefaRequest;
import com.andrei.tarefas_api.dto.TarefaResponse;
import com.andrei.tarefas_api.exception.TarefaNotFoundException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras de negócio das tarefas. O controller só cuida de HTTP. */
@Service
@Transactional(readOnly = true)
public class TarefaService {

    private final TarefaRepository repository;

    public TarefaService(TarefaRepository repository) {
        this.repository = repository;
    }

    public PaginaResponse<TarefaResponse> listar(String responsavel, Boolean concluida, Pageable pageable) {
        String filtro = (responsavel == null || responsavel.isBlank()) ? null : responsavel.trim();
        return PaginaResponse.from(repository.buscar(filtro, concluida, pageable).map(TarefaResponse::from));
    }

    public TarefaResponse buscar(Long id) {
        return TarefaResponse.from(encontrar(id));
    }

    @Transactional
    public TarefaResponse criar(TarefaRequest req) {
        Tarefa nova = new Tarefa(req.nome(), req.dataEntrega(), req.responsavel());
        return TarefaResponse.from(repository.save(nova));
    }

    @Transactional
    public TarefaResponse atualizar(Long id, TarefaRequest req) {
        Tarefa tarefa = encontrar(id);
        tarefa.atualizar(req.nome(), req.dataEntrega(), req.responsavel());
        return TarefaResponse.from(tarefa); // dirty checking: o JPA salva no commit
    }

    @Transactional
    public TarefaResponse concluir(Long id) {
        Tarefa tarefa = encontrar(id);
        tarefa.concluir();
        return TarefaResponse.from(tarefa);
    }

    @Transactional
    public void deletar(Long id) {
        repository.delete(encontrar(id));
    }

    private Tarefa encontrar(Long id) {
        return repository.findById(id).orElseThrow(() -> new TarefaNotFoundException(id));
    }
}
