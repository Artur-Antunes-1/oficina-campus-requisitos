package br.edu.oficinacampus.infraestrutura.catalogopublico;

import br.edu.oficinacampus.aplicacao.catalogo.OficinaPublica;
import br.edu.oficinacampus.dominio.catalogo.Oficina;
import br.edu.oficinacampus.dominio.compartilhado.Estado;
import java.util.UUID;

record EventoOficina(String id, long versao, OficinaPublica publicada) {
    EventoOficina {
        if (id == null || id.length() != 36 || !UUID.fromString(id).toString().equals(id) || versao < 1) {
            throw new IllegalArgumentException("Identidade ou versão inválida no evento de oficina.");
        }
        if (publicada != null && (!id.equals(publicada.id()) || publicada.titulo() == null
            || publicada.apresentacao() == null || publicada.modalidade() == null
            || publicada.duracao() < 1 || publicada.duracao() > 480)) {
            throw new IllegalArgumentException("Dados inválidos no evento de publicação de oficina.");
        }
    }

    static EventoOficina de(Oficina oficina) {
        var controle = oficina.controle();
        OficinaPublica publicada = controle.estado() == Estado.VISIVEL ? OficinaPublica.de(oficina) : null;
        return new EventoOficina(controle.id(), controle.versao(), publicada);
    }
}
