package br.edu.oficinacampus.apresentacao.catalogo;

import br.edu.oficinacampus.aplicacao.catalogo.OficinaPublica;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipInputStream;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CatalogosPdfTest {
    @Test
    void exportaUmaVezCadaCategoriaComOMesmoConteudoNosDoisModos() throws IOException {
        var servico = new CatalogosPdf(4);
        try {
            var oficinas = List.of(
                new OficinaPublica("1", "Robótica criativa", "Construção de um protótipo com a turma.", "Híbrida", 90, "Tecnologia"),
                new OficinaPublica("2", "Medição em campo", "Investigação de hipóteses.", "Presencial", 60, "Ciência"),
                new OficinaPublica("3", "Oficina antiga", "Registro sem categoria que já estava publicado.", "Online", 75, null)
            );
            var sequencial = servico.gerar(() -> oficinas, false);
            var paralelo = servico.gerar(() -> oficinas, true);
            var pdfs = textos(paralelo.zip());
            assertEquals(textos(sequencial.zip()), pdfs);
            assertEquals(List.of("ciencia.pdf", "sem-categoria.pdf", "tecnologia.pdf"), List.copyOf(pdfs.keySet()));
            assertTrue(pdfs.get("ciencia.pdf").contains("Medição em campo"));
            assertTrue(pdfs.get("sem-categoria.pdf").contains("Oficina antiga"));
            assertTrue(pdfs.get("tecnologia.pdf").contains("Robótica criativa"));
            assertFalse(pdfs.get("tecnologia.pdf").contains("Medição em campo"));
            assertEquals(3, paralelo.oficinas());
            assertEquals(3, paralelo.categorias());
            assertEquals(1, sequencial.threads());
            assertEquals(Math.min(3, Runtime.getRuntime().availableProcessors()), paralelo.threads());
            assertTrue(textos(servico.gerar(List::of, true).zip()).isEmpty());
        } finally {
            servico.encerrar();
        }
    }

    @Test
    void quebraLinhasEPaginasSemPerderOFinalDaDescricao() throws IOException {
        String descricao = "Discussão de hipóteses, desenho do experimento e análise coletiva.\n".repeat(22)
            + "Exemplo 🚀 " + "x".repeat(200) + " Fim do roteiro.";
        var oficinas = List.of(
            new OficinaPublica("1", "Investigação científica", descricao, "Presencial", 60, "Ciência"),
            new OficinaPublica("2", "Oficina seguinte", descricao, "Online", 90, "Ciência")
        );
        try (var pdf = Loader.loadPDF(PdfCatalogo.gerar("Ciência", oficinas))) {
            assertTrue(pdf.getNumberOfPages() > 1);
            String texto = new PDFTextStripper().getText(pdf);
            assertTrue(texto.contains("Exemplo ?"));
            assertTrue(texto.contains("Oficina seguinte"));
            assertEquals(2, texto.split("Fim do roteiro\\.", -1).length - 1);
        }
    }

    private Map<String, String> textos(byte[] zip) throws IOException {
        Map<String, String> textos = new LinkedHashMap<>();
        try (var entradas = new ZipInputStream(new ByteArrayInputStream(zip))) {
            for (var entrada = entradas.getNextEntry(); entrada != null; entrada = entradas.getNextEntry()) {
                try (var pdf = Loader.loadPDF(entradas.readAllBytes())) {
                    assertNull(textos.put(entrada.getName(), new PDFTextStripper().getText(pdf)));
                }
            }
        }
        return textos;
    }
}
