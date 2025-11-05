package br.com.bigquery.integracao.repository;

import br.com.bigquery.integracao.model.ResultadoTaxa;
import com.google.cloud.bigquery.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Repository
@RequiredArgsConstructor
public class BigQueryRepository {

    private final BigQuery bigQuery;

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.bigquery.dataset}")
    private String dataset;

    public List<ResultadoTaxa> processarTaxasDoDia(int timeoutSeconds) {
        log.info("Iniciando consulta de processamento de taxas do dia...");

        String query = String.format(
                "SELECT " +
                        "t.idCliente, " +
                        "t.idTransacao, " +
                        "t.bandeira, " +
                        "t.valor, " +
                        "r.taxaPercentual, " +
                        "(t.valor * r.taxaPercentual / 100) AS taxaAplicada " +
                        "FROM " +
                        "`%s.%s.transacoes_hoje` AS t " +
                        "JOIN " +
                        "`%s.%s.clientes` AS c " +
                        "ON t.idCliente = c.idCliente " +
                        "JOIN " +
                        "`%s.%s.regras_taxas` AS r " +
                        "ON r.tipoCliente = c.tipoCliente " +
                        "AND r.bandeira = t.bandeira " +
                        "WHERE " +
                        "t.status = 'APROVADA'",
                projectId, dataset,
                projectId, dataset,
                projectId, dataset
        );

        log.debug("Executando query: {}", query);

        QueryJobConfiguration queryConfig = QueryJobConfiguration.newBuilder(query)
                .setUseLegacySql(false)
                .build();

        JobId jobId = JobId.of(UUID.randomUUID().toString());
        Job queryJob = bigQuery.create(JobInfo.newBuilder(queryConfig).setJobId(jobId).build());

        try {
            queryJob = queryJob.waitFor(
                    Job.WaitOption.initialRetryDelay(1000L),
                    Job.WaitOption.maxRetryDelay(10000L),
                    Job.WaitOption.totalTimeout(com.google.cloud.RetryOption.totalTimeout(timeoutSeconds * 1000L))
            );

            if (queryJob == null) {
                throw new RuntimeException("Job não foi criado devido a um erro desconhecido");
            }

            if (queryJob.getStatus().getError() != null) {
                throw new RuntimeException("Falha na execução da query: " + queryJob.getStatus().getError());
            }

            TableResult result = queryJob.getQueryResults();
            List<ResultadoTaxa> resultados = new ArrayList<>();

            for (FieldValueList row : result.iterateAll()) {
                ResultadoTaxa resultadoTaxa = new ResultadoTaxa(
                        row.get("idTransacao").getStringValue(),
                        row.get("idCliente").getStringValue(),
                        row.get("bandeira").getStringValue(),
                        row.get("valor").getDoubleValue(),
                        row.get("taxaPercentual").getDoubleValue(),
                        row.get("taxaAplicada").getDoubleValue()
                );
                resultados.add(resultadoTaxa);
            }

            log.info("Consulta concluída. {} resultados encontrados.", resultados.size());
            return resultados;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Query interrompida", e);
        }
    }

    public void inserirResultados(List<ResultadoTaxa> resultados) {
        if (resultados == null || resultados.isEmpty()) {
            log.warn("Nenhum resultado para inserir");
            return;
        }

        log.info("Inserindo {} resultados na tabela resultados_taxas...", resultados.size());

        TableId tableId = TableId.of(projectId, dataset, "resultados_taxas");

        List<InsertAllRequest.RowToInsert> rows = new ArrayList<>();
        for (ResultadoTaxa resultado : resultados) {
            InsertAllRequest.RowToInsert row = InsertAllRequest.RowToInsert.of(
                    "idTransacao", resultado.getIdTransacao(),
                    "idCliente", resultado.getIdCliente(),
                    "bandeira", resultado.getBandeira(),
                    "valor", resultado.getValor(),
                    "taxaPercentual", resultado.getTaxaPercentual(),
                    "taxaAplicada", resultado.getTaxaAplicada()
            );
            rows.add(row);
        }

        InsertAllRequest insertRequest = InsertAllRequest.newBuilder(tableId)
                .setRows(rows)
                .build();

        InsertAllResponse response = bigQuery.insertAll(insertRequest);

        if (response.hasErrors()) {
            log.error("Erros ao inserir dados no BigQuery:");
            for (Map.Entry<Long, List<BigQueryError>> entry : response.getInsertErrors().entrySet()) {
                log.error("Linha {}: {}", entry.getKey(), entry.getValue());
            }
            throw new RuntimeException("Falha ao inserir resultados no BigQuery");
        }

        log.info("{} resultados inseridos com sucesso na tabela resultados_taxas", resultados.size());
    }
}

