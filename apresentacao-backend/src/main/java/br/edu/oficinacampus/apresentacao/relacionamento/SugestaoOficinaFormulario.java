package br.edu.oficinacampus.apresentacao.relacionamento;

/** Contrato HTTP tipado; as invariantes são impostas pelo agregado. */
public record SugestaoOficinaFormulario(String titulo, String descricao, String justificativa, String publico) { }
