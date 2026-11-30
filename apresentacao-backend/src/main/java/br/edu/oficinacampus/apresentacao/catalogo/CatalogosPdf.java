package br.edu.oficinacampus.apresentacao.catalogo;

import br.edu.oficinacampus.aplicacao.catalogo.OficinaPublica;
import jakarta.annotation.PreDestroy;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@ConditionalOnWebApplication
class CatalogosPdf {
    private static final String SEM_CATEGORIA = "Sem categoria";

    record Lote(byte[] zip, int oficinas, int categorias, int threads, String tempos) {}
    private record Arquivo(String nome, byte[] conteudo) {}

    private final int paralelismo;
    private final ExecutorService pool;
    private final Semaphore vaga = new Semaphore(1);

    CatalogosPdf(@Value("${campus.catalogo.pdf.paralelismo:4}") int configurado) {
        paralelismo = Math.max(1, Math.min(configurado, Runtime.getRuntime().availableProcessors()));
        pool = Executors.newFixedThreadPool(paralelismo);
    }

    Lote gerar(Supplier<List<OficinaPublica>> consultar, boolean paralelo) throws IOException {
        if (!vaga.tryAcquire()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Já existe um lote em geração.");
        }
        try {
            long inicio = System.nanoTime();
            List<OficinaPublica> oficinas = consultar.get();
            long consultado = System.nanoTime();
            var grupos = new TreeMap<String, List<OficinaPublica>>();
            for (OficinaPublica oficina : oficinas) {
                String categoria = oficina.categoria() == null ? SEM_CATEGORIA : oficina.categoria();
                grupos.computeIfAbsent(categoria, chave -> new ArrayList<>()).add(oficina);
            }
            var ordem = Comparator.comparing(OficinaPublica::titulo).thenComparing(OficinaPublica::id);
            grupos.values().forEach(grupo -> grupo.sort(ordem));
            long agrupado = System.nanoTime();

            int threads = Math.min(grupos.size(), paralelo ? paralelismo : 1);
            List<Arquivo> arquivos;
            if (threads > 1) {
                List<Callable<Arquivo>> tarefas = grupos.entrySet().stream()
                    .<Callable<Arquivo>>map(grupo -> () -> renderizar(grupo.getKey(), grupo.getValue())).toList();
                arquivos = emParalelo(tarefas);
            } else {
                arquivos = new ArrayList<>(grupos.size());
                for (var grupo : grupos.entrySet()) arquivos.add(renderizar(grupo.getKey(), grupo.getValue()));
            }
            long renderizado = System.nanoTime();
            byte[] zip = compactar(arquivos);
            long fim = System.nanoTime();
            String tempos = String.format(Locale.ROOT,
                "consulta;dur=%.3f, agrupamento;dur=%.3f, pdf;dur=%.3f, zip;dur=%.3f, lote;dur=%.3f",
                ms(consultado - inicio), ms(agrupado - consultado), ms(renderizado - agrupado),
                ms(fim - renderizado), ms(fim - inicio));
            return new Lote(zip, oficinas.size(), grupos.size(), threads, tempos);
        } finally {
            vaga.release();
        }
    }

    private List<Arquivo> emParalelo(List<Callable<Arquivo>> tarefas) throws IOException {
        try {
            var resultados = new ArrayList<Arquivo>(tarefas.size());
            for (var futuro : pool.invokeAll(tarefas)) resultados.add(futuro.get());
            return resultados;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Geração dos catálogos interrompida.", e);
        } catch (ExecutionException e) {
            throw new IOException("Falha ao gerar um dos catálogos.", e.getCause());
        }
    }

    private static Arquivo renderizar(String categoria, List<OficinaPublica> oficinas) throws IOException {
        String nome = Normalizer.normalize(categoria, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        return new Arquivo(nome + ".pdf", PdfCatalogo.gerar(categoria, oficinas));
    }

    private static byte[] compactar(List<Arquivo> arquivos) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(bytes)) {
            // Os fluxos de conteúdo dos PDFs já são comprimidos.
            zip.setLevel(Deflater.NO_COMPRESSION);
            for (Arquivo arquivo : arquivos) {
                var entrada = new ZipEntry(arquivo.nome());
                entrada.setTimeLocal(LocalDateTime.of(1980, 1, 1, 0, 0));
                zip.putNextEntry(entrada);
                zip.write(arquivo.conteudo());
                zip.closeEntry();
            }
        }
        return bytes.toByteArray();
    }

    private static double ms(long nanos) {
        return nanos / 1_000_000.0;
    }

    @PreDestroy
    void encerrar() {
        pool.shutdownNow();
    }
}
