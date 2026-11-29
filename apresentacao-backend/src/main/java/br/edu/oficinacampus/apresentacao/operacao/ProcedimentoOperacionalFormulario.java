package br.edu.oficinacampus.apresentacao.operacao;

/** Contrato HTTP tipado; as invariantes são impostas pelo agregado. */
public record ProcedimentoOperacionalFormulario(String titulo, String finalidade, String passos, String situacao) { }
