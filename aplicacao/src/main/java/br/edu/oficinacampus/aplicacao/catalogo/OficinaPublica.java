package br.edu.oficinacampus.aplicacao.catalogo;

import br.edu.oficinacampus.dominio.catalogo.Oficina;

public record OficinaPublica(String id, String titulo, String apresentacao, String modalidade, int duracao,
                            String categoria) {
    public static OficinaPublica de(Oficina oficina) {
        return new OficinaPublica(oficina.controle().id(), oficina.titulo(), oficina.apresentacao(),
            oficina.modalidade(), oficina.duracao(), oficina.categoria());
    }
}
