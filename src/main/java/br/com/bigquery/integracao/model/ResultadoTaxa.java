package br.com.bigquery.integracao.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoTaxa {
    private String idTransacao;
    private String idCliente;
    private String bandeira;
    private Double valor;
    private Double taxaPercentual;
    private Double taxaAplicada;
}

