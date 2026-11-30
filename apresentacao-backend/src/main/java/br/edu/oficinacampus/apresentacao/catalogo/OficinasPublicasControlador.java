package br.edu.oficinacampus.apresentacao.catalogo;

import br.edu.oficinacampus.aplicacao.catalogo.ConsultaOficinasPublicas;
import br.edu.oficinacampus.aplicacao.catalogo.OficinaPublica;
import br.edu.oficinacampus.aplicacao.catalogo.OficinaServico;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@ConditionalOnWebApplication
public class OficinasPublicasControlador {
    private final ConsultaOficinasPublicas consulta;
    private final CatalogosPdf catalogos;

    public OficinasPublicasControlador(ObjectProvider<ConsultaOficinasPublicas> projecao, OficinaServico oficinas,
                                      CatalogosPdf catalogos) {
        this.consulta = projecao.getIfAvailable(() -> oficinas::publicadas);
        this.catalogos = catalogos;
    }

    @GetMapping("/api/portal/oficinas")
    public List<OficinaPublica> listar() {
        return consulta.publicadas();
    }

    @GetMapping("/api/portal/oficinas/catalogos.zip")
    public ResponseEntity<byte[]> exportar(@RequestParam(defaultValue = "paralelo") String modo) throws IOException {
        boolean paralelo = switch (modo) {
            case "paralelo" -> true;
            case "sequencial" -> false;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Modo de geração inválido.");
        };
        var lote = catalogos.gerar(consulta::publicadas, paralelo);
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("application/zip"))
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename("catalogos-oficina-campus.zip").build().toString())
            .header(HttpHeaders.CACHE_CONTROL, "no-store")
            .header("Server-Timing", lote.tempos())
            .header("X-Catalogo-Oficinas", Integer.toString(lote.oficinas()))
            .header("X-Catalogo-Categorias", Integer.toString(lote.categorias()))
            .header("X-Catalogo-Threads", Integer.toString(lote.threads()))
            .body(lote.zip());
    }
}
