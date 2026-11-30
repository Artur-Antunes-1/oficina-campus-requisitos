package br.edu.oficinacampus.apresentacao.catalogo;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Contrato HTTP tipado; as invariantes são impostas pelo agregado. */
public record OficinaFormulario(String titulo, String apresentacao, String modalidade, Integer duracao,
                               @JsonInclude(JsonInclude.Include.NON_NULL) String categoria) { }
