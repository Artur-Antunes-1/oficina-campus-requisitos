package br.edu.oficinacampus.apresentacao.relacionamento;

/** Contrato HTTP tipado; as invariantes são impostas pelo agregado. */
public record FichaParticipanteFormulario(String nome, String contato, String area, String observacoes) { }
