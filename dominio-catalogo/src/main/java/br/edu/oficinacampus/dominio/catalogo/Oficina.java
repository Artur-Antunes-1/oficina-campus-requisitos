package br.edu.oficinacampus.dominio.catalogo;

import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.List;
import java.util.Objects;

/** Raiz do agregado oficina; valida seus próprios valores sem consultar outros cadastros. */
public record Oficina(Controle controle, String titulo, String apresentacao, String modalidade,
                      Integer duracao, String categoria) implements Cadastro<Oficina> {
    public static final List<String> CATEGORIAS = List.of(
        "Arte e cultura", "Bem-estar", "Ciência", "Comunicação", "Educação", "Empreendedorismo",
        "Sustentabilidade", "Tecnologia");

    public Oficina {
        Objects.requireNonNull(controle);
        titulo = Validacao.texto("Título", titulo, 1, 100, true);
        apresentacao = Validacao.texto("Apresentação", apresentacao, 1, 2000, true);
        modalidade = Validacao.opcao("Modalidade", modalidade, "Presencial", "Online", "Híbrida");
        duracao = Validacao.inteiro("Duração em minutos", duracao, 1, 480, true);
        categoria = categoria == null || categoria.isBlank() ? null
            : Validacao.opcao("Categoria", categoria, CATEGORIAS.toArray(String[]::new));
    }

    public Oficina(Controle controle, String titulo, String apresentacao, String modalidade, Integer duracao) {
        this(controle, titulo, apresentacao, modalidade, duracao, null);
    }

    public Oficina comControle(Controle novo) {
        return new Oficina(novo, titulo, apresentacao, modalidade, duracao, categoria);
    }
}
