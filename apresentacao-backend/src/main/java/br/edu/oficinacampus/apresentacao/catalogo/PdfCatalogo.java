package br.edu.oficinacampus.apresentacao.catalogo;

import br.edu.oficinacampus.aplicacao.catalogo.OficinaPublica;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts.FontName;

final class PdfCatalogo implements AutoCloseable {
    private static final Color MARINHO = new Color(21, 42, 61);
    private static final Color VERDE = new Color(18, 103, 87);
    private static final float MARGEM = 48;
    private static final float LARGURA = PDRectangle.A4.getWidth() - 2 * MARGEM;
    private final PDDocument documento = new PDDocument();
    private final PDFont regular = new PDType1Font(FontName.HELVETICA);
    private final PDFont negrito = new PDType1Font(FontName.HELVETICA_BOLD);
    private final String categoria;
    private final int total;
    private PDPageContentStream pagina;
    private float y;
    private int numero;

    private PdfCatalogo(String categoria, int total) {
        this.categoria = categoria;
        this.total = total;
    }

    static byte[] gerar(String categoria, List<OficinaPublica> oficinas) throws IOException {
        try (var pdf = new PdfCatalogo(categoria, oficinas.size())) {
            pdf.documento.getDocumentInformation().setTitle("Oficina Campus - " + categoria);
            pdf.novaPagina();
            for (OficinaPublica oficina : oficinas) pdf.oficina(oficina);
            pdf.fecharPagina();
            var bytes = new ByteArrayOutputStream();
            pdf.documento.save(bytes);
            return bytes.toByteArray();
        }
    }

    private void novaPagina() throws IOException {
        fecharPagina();
        var folha = new PDPage(PDRectangle.A4);
        documento.addPage(folha);
        pagina = new PDPageContentStream(documento, folha);
        float topo = folha.getMediaBox().getHeight();
        pagina.setNonStrokingColor(MARINHO);
        pagina.addRect(0, topo - 126, folha.getMediaBox().getWidth(), 126);
        pagina.fill();
        texto("OFICINA CAMPUS  /  CATÁLOGO DE OFICINAS", negrito, 10, Color.WHITE, topo - 43);
        texto(categoria, negrito, 24, Color.WHITE, topo - 76);
        texto(total + (total == 1 ? " oficina publicada" : " oficinas publicadas"), regular, 11,
            Color.WHITE, topo - 100);
        texto("Oficina Campus  /  Página " + ++numero, regular, 9, VERDE, 29);
        y = topo - 155;
    }

    private void oficina(OficinaPublica oficina) throws IOException {
        var titulo = linhas(oficina.titulo(), negrito, 14);
        if (y < 76 + titulo.size() * 17) novaPagina();
        for (String linha : titulo) {
            texto(linha, negrito, 14, MARINHO, y);
            y -= 17;
        }
        texto(oficina.modalidade() + "  •  " + oficina.duracao() + " min", negrito, 10, VERDE, y);
        y -= 17;
        for (String paragrafo : oficina.apresentacao().split("\\R", -1)) {
            for (String linha : linhas(paragrafo, regular, 11)) {
                if (y < 58) novaPagina();
                texto(linha, regular, 11, MARINHO, y);
                y -= 14;
            }
            y -= 3;
        }
        y -= 15;
    }

    private static List<String> linhas(String texto, PDFont fonte, float tamanho) throws IOException {
        String seguro = textoCodificavel(texto, fonte);
        var linhas = new ArrayList<String>();
        var linha = new StringBuilder();
        float largura = 0;
        float espaco = largura(" ", fonte, tamanho);
        for (String palavra : seguro.split("\\s+")) {
            if (palavra.isEmpty()) continue;
            float larguraPalavra = largura(palavra, fonte, tamanho);
            if (linha.length() > 0 && largura + espaco + larguraPalavra > LARGURA) {
                linhas.add(linha.toString());
                linha.setLength(0);
                largura = 0;
            }
            if (larguraPalavra > LARGURA) {
                for (int i = 0; i < palavra.length(); i++) {
                    String letra = palavra.substring(i, i + 1);
                    float avanco = largura(letra, fonte, tamanho);
                    if (largura + avanco > LARGURA) {
                        linhas.add(linha.toString());
                        linha.setLength(0);
                        largura = 0;
                    }
                    linha.append(letra);
                    largura += avanco;
                }
            } else {
                if (linha.length() > 0) {
                    linha.append(' ');
                    largura += espaco;
                }
                linha.append(palavra);
                largura += larguraPalavra;
            }
        }
        linhas.add(linha.toString());
        return linhas;
    }

    private static String textoCodificavel(String texto, PDFont fonte) throws IOException {
        String normalizado = Normalizer.normalize(texto, Normalizer.Form.NFC);
        var seguro = new StringBuilder(normalizado.length());
        for (int offset = 0; offset < normalizado.length();) {
            int ponto = normalizado.codePointAt(offset);
            offset += Character.charCount(ponto);
            if (ponto >= 32 && ponto <= 126) {
                seguro.append((char) ponto);
            } else if (Character.isWhitespace(ponto) || Character.isSpaceChar(ponto) || Character.isISOControl(ponto)) {
                seguro.append(' ');
            } else {
                String caractere = new String(Character.toChars(ponto));
                try {
                    fonte.encode(caractere);
                    seguro.append(caractere);
                } catch (IllegalArgumentException ignorado) {
                    seguro.append('?');
                }
            }
        }
        return seguro.toString();
    }

    private static float largura(String texto, PDFont fonte, float tamanho) throws IOException {
        return fonte.getStringWidth(texto) * tamanho / 1000;
    }

    private void texto(String texto, PDFont fonte, float tamanho, Color cor, float posicao) throws IOException {
        if (texto.isEmpty()) return;
        pagina.beginText();
        pagina.setFont(fonte, tamanho);
        pagina.setNonStrokingColor(cor);
        pagina.newLineAtOffset(MARGEM, posicao);
        pagina.showText(texto);
        pagina.endText();
    }

    private void fecharPagina() throws IOException {
        if (pagina != null) {
            pagina.close();
            pagina = null;
        }
    }

    @Override
    public void close() throws IOException {
        try {
            fecharPagina();
        } finally {
            documento.close();
        }
    }
}
