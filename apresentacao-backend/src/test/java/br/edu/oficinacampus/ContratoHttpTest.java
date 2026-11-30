package br.edu.oficinacampus;

import br.edu.oficinacampus.apresentacao.metadados.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT, properties={"spring.datasource.url=jdbc:h2:mem:contratos;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop"})
class ContratoHttpTest {
    @Autowired TestRestTemplate http;
    @Autowired CatalogoFormularios catalogo;
    private String url(Formulario f) { return "/api/registros/"+f.id(); }
    private void rejeitar(Formulario f, String campo, Object valor) {
        Map<String,Object> dados = new LinkedHashMap<>(f.seeds().get(0)); dados.put(campo, valor);
        var resposta = http.postForEntity(url(f), Map.of("dados", dados), Map.class);
        assertEquals(400, resposta.getStatusCode().value(), () -> f.id()+"/"+campo+": "+resposta.getBody());
    }
    @TestFactory Stream<DynamicTest> interfaceEApiCompartilhamContratoSemCoercao() {
        List<DynamicTest> testes = new ArrayList<>();
        for (var f : catalogo.todos()) {
            testes.add(DynamicTest.dynamicTest(f.id()+": exemplo via HTTP e consulta", () -> {
                var resposta = http.postForEntity(url(f), Map.of("dados", f.seeds().get(0)), Map.class);
                assertEquals(201, resposta.getStatusCode().value(), () -> String.valueOf(resposta.getBody()));
                var salvo = resposta.getBody();
                var consultado = http.getForEntity(url(f)+"/"+salvo.get("id"), Map.class);
                assertEquals(salvo, consultado.getBody());
                assertEquals(f.seeds().get(0), salvo.get("dados"));
            }));
            testes.add(DynamicTest.dynamicTest(f.id()+": campo desconhecido", () -> rejeitar(f, "inexistente", "valor")));
            for (var campo : f.fields()) {
                testes.add(DynamicTest.dynamicTest(f.id()+"/"+campo.key()+": tipo inválido", () -> rejeitar(f, campo.key(), Map.of("errado", true))));
                if (campo.kind().equals("number")) for (Object v : List.of(campo.min()-1, campo.max()+1, 1.5, "2"))
                    testes.add(DynamicTest.dynamicTest(f.id()+"/"+campo.key()+": rejeitar "+v, () -> rejeitar(f, campo.key(), v)));
                if (campo.required()) testes.add(DynamicTest.dynamicTest(f.id()+"/"+campo.key()+": obrigatório", () -> rejeitar(f, campo.key(), null)));
            }
        }
        return testes.stream();
    }
    @Test void consultasEIsolamentoDaEdicao() {
        assertEquals(400, http.getForEntity("/api/registros/oficinas?limite=101", Map.class).getStatusCode().value());
        assertEquals(400, http.getForEntity("/api/registros/oficinas?estado=INVALIDO", Map.class).getStatusCode().value());
        assertEquals(404, http.getForEntity("/api/registros/oficinas/inexistente", Map.class).getStatusCode().value());
        if (catalogo.todos().size()==4) {
            for (String exclusivo : List.of("participantes","equipamentos","materiais","tarefas"))
                assertEquals(404, http.getForEntity("/api/registros/"+exclusivo, Map.class).getStatusCode().value());
            assertEquals(List.of(), http.getForObject("/api/public/conteudo", List.class));
        } else assertEquals(20, catalogo.todos().size());
    }
    @Test void tiposEscalaresNaoSaoTransformadosEmTexto() {
        var oficina = catalogo.obter("oficinas");
        rejeitar(oficina, "titulo", 123);
        rejeitar(oficina, "titulo", true);
        if (catalogo.todos().size()==20) rejeitar(catalogo.obter("kits"), "componentes", List.of(123));
    }
    @Test void buscaIgnoraNulosENaoCombinaCamposDistintos() {
        var dados = new LinkedHashMap<String,Object>();
        dados.put("nome", "Nome de pesquisa"); dados.put("localizacao", "Bloco de teste");
        dados.put("descricao", ""); dados.put("capacidade", null);
        Map salvo = http.postForObject("/api/registros/espacos", Map.of("dados", dados), Map.class);
        for (String query : List.of("null", "pesquisa Bloco")) {
            Map pagina = http.getForObject("/api/registros/espacos?q={q}", Map.class, query);
            assertFalse(((List<Map>) pagina.get("items")).stream().anyMatch(r -> r.get("id").equals(salvo.get("id"))));
        }
        Map pagina = http.getForObject("/api/registros/espacos?q=pesquisa", Map.class);
        assertTrue(((List<Map>) pagina.get("items")).stream().anyMatch(r -> r.get("id").equals(salvo.get("id"))));
    }
    @Test void frontendEmpacotadoDisponivelNaMesmaOrigem() {
        var pagina = http.getForEntity("/", String.class);
        assertEquals(200, pagina.getStatusCode().value());
        assertTrue(pagina.getBody().contains("catalogo.js"));
        assertEquals(200, http.getForEntity("/app.js", String.class).getStatusCode().value());
    }
}
