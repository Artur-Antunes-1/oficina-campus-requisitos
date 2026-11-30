package br.edu.oficinacampus.infraestrutura.catalogopublico;

import br.edu.oficinacampus.dominio.catalogo.Oficina;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Profile("distribuido & !worker")
public class OutboxOficinas {
    record Pendente(long id, String payload) {}

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public OutboxOficinas(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void registrar(Oficina oficina) {
        try {
            jdbc.update("INSERT INTO oficinas_outbox (payload) VALUES (?)",
                json.writeValueAsString(EventoOficina.de(oficina)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Falha ao serializar a alteração da oficina.", e);
        }
    }

    List<Pendente> pendentes() {
        return jdbc.query("SELECT id, payload FROM oficinas_outbox ORDER BY id LIMIT 50",
            (row, index) -> new Pendente(row.getLong("id"), row.getString("payload")));
    }

    void confirmar(long id) {
        jdbc.update("DELETE FROM oficinas_outbox WHERE id = ?", id);
    }
}
