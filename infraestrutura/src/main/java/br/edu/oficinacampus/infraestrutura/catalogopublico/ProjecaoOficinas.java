package br.edu.oficinacampus.infraestrutura.catalogopublico;

import br.edu.oficinacampus.aplicacao.catalogo.ConsultaOficinasPublicas;
import br.edu.oficinacampus.aplicacao.catalogo.OficinaPublica;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Profile("distribuido")
class ProjecaoOficinas implements ConsultaOficinasPublicas {
    private final JdbcTemplate jdbc;

    ProjecaoOficinas(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    boolean aplicar(EventoOficina evento) {
        OficinaPublica oficina = evento.publicada();
        return jdbc.update("""
            INSERT INTO oficinas_publicas (oficina_id, versao, visivel, titulo, apresentacao, modalidade, duracao, categoria)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (oficina_id) DO UPDATE SET
                versao = EXCLUDED.versao,
                visivel = EXCLUDED.visivel,
                titulo = EXCLUDED.titulo,
                apresentacao = EXCLUDED.apresentacao,
                modalidade = EXCLUDED.modalidade,
                duracao = EXCLUDED.duracao,
                categoria = EXCLUDED.categoria
            WHERE oficinas_publicas.versao < EXCLUDED.versao
            """, evento.id(), evento.versao(), oficina != null, oficina == null ? null : oficina.titulo(),
            oficina == null ? null : oficina.apresentacao(), oficina == null ? null : oficina.modalidade(),
            oficina == null ? null : oficina.duracao(), oficina == null ? null : oficina.categoria()) == 1;
    }

    @Override
    public List<OficinaPublica> publicadas() {
        return jdbc.query("""
            SELECT oficina_id, titulo, apresentacao, modalidade, duracao, categoria
            FROM oficinas_publicas WHERE visivel ORDER BY titulo, oficina_id
            """, (row, index) -> new OficinaPublica(row.getString("oficina_id"), row.getString("titulo"),
            row.getString("apresentacao"), row.getString("modalidade"), row.getInt("duracao"),
            row.getString("categoria")));
    }
}
