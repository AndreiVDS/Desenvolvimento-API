package com.andrei.tarefas_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de ponta a ponta contra um MySQL de verdade, que o Testcontainers sobe em Docker.
 * Prova que as migrações do Flyway, o mapeamento JPA e a API funcionam juntos no banco de produção.
 * Sem Docker na máquina, o teste é pulado (não falha).
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "spring.datasource.url=", "spring.datasource.driver-class-name=", // usa o MySQL do container
        "spring.datasource.username=", "spring.datasource.password="
})
class TarefaMySqlIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4");

    @Autowired
    TestRestTemplate http;

    @Test
    void fluxo_completo_criar_concluir_e_bloquear_alteracao() {
        var nova = Map.of("nome", "Deploy", "dataEntrega", LocalDate.now().plusDays(1).toString(),
                "responsavel", "Andrei");

        var criada = http.postForEntity("/tarefas", nova, Map.class);
        assertThat(criada.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Object id = criada.getBody().get("id");

        var concluida = http.exchange("/tarefas/" + id + "/concluir", HttpMethod.PATCH, null, Map.class);
        assertThat(concluida.getBody().get("concluida")).isEqualTo(true);

        var alterar = http.exchange("/tarefas/" + id, HttpMethod.PUT, new HttpEntity<>(nova), Map.class);
        assertThat(alterar.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        var pagina = http.getForObject("/tarefas?concluida=true", Map.class);
        assertThat(pagina.get("totalItens")).isEqualTo(1);

        var saude = http.getForObject("/actuator/health", Map.class);
        assertThat(saude.get("status")).isEqualTo("UP");
    }
}
