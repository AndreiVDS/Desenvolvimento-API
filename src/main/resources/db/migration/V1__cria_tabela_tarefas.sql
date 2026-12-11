-- Versão 1 do banco. O Flyway aplica cada arquivo V<n>__*.sql uma única vez, em ordem,
-- e registra na tabela flyway_schema_history. Mudou o banco? Crie um V2, nunca edite o V1.
CREATE TABLE tarefas (
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome         VARCHAR(120) NOT NULL,
    data_entrega DATE         NOT NULL,
    responsavel  VARCHAR(120) NOT NULL,
    concluida    BOOLEAN      NOT NULL DEFAULT FALSE,
    criada_em    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_tarefas_responsavel ON tarefas (responsavel);
