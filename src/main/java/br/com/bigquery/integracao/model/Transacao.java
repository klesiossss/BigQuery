package br.com.bigquery.integracao.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transacao {
    private String idTransacao;
    private String idCliente;
    private String bandeira;
    private Double valor;
    private String status;
    private LocalDateTime data;
}

