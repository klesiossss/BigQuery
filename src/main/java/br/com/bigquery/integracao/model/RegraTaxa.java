package br.com.bigquery.integracao.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegraTaxa {
    private String tipoCliente;
    private String bandeira;
    private Double taxaPercentual;
}

