package br.com.bigquery.integracao.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {
    private String idCliente;
    private String tipoCliente;
    private String categoria;
    private Double limite;
}

