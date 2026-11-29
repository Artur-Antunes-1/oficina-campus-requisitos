package br.edu.oficinacampus.apresentacao.operacao;

/** Contrato HTTP tipado; as invariantes são impostas pelo agregado. */
public record TrilhaEstudoFormulario(String titulo, String objetivo, String etapas, String situacao) { }
