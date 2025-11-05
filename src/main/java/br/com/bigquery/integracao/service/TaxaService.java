package br.com.bigquery.integracao.service;

import br.com.bigquery.integracao.model.ResultadoTaxa;
import br.com.bigquery.integracao.repository.BigQueryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaxaService {

    private final BigQueryRepository bigQueryRepository;

    @Value("${gcp.bigquery.timeout-seconds:300}")
    private int timeoutSeconds;

    public ProcessamentoResultado processarTaxasDoDia() {
        log.info("=== Iniciando processamento de taxas do dia ===");

        try {
            List<ResultadoTaxa> resultados = bigQueryRepository.processarTaxasDoDia(timeoutSeconds);
            log.info("Processadas {} transações", resultados.size());

            if (!resultados.isEmpty()) {
                bigQueryRepository.inserirResultados(resultados);
            }

            double taxaMedia = resultados.stream()
                    .mapToDouble(ResultadoTaxa::getTaxaPercentual)
                    .average()
                    .orElse(0.0);

            double valorTotalTaxas = resultados.stream()
                    .mapToDouble(ResultadoTaxa::getTaxaAplicada)
                    .sum();

            ProcessamentoResultado resultado = new ProcessamentoResultado(
                    resultados.size(),
                    taxaMedia,
                    valorTotalTaxas
            );

            log.info("=== Processamento concluído com sucesso ===");
            log.info("Total de transações: {}", resultado.getTotalTransacoes());
            log.info("Taxa média: {:.2f}%", String.format("%.2f", resultado.getTaxaMedia()));
            log.info("Valor total de taxas: R$ {}", String.format("%.2f", resultado.getValorTotalTaxas()));

            return resultado;

        } catch (Exception e) {
            log.error("Erro ao processar taxas do dia: {}", e.getMessage(), e);
            throw new RuntimeException("Falha no processamento de taxas: " + e.getMessage(), e);
        }
    }

    public static class ProcessamentoResultado {
        private final int totalTransacoes;
        private final double taxaMedia;
        private final double valorTotalTaxas;

        public ProcessamentoResultado(int totalTransacoes, double taxaMedia, double valorTotalTaxas) {
            this.totalTransacoes = totalTransacoes;
            this.taxaMedia = taxaMedia;
            this.valorTotalTaxas = valorTotalTaxas;
        }

        public int getTotalTransacoes() {
            return totalTransacoes;
        }

        public double getTaxaMedia() {
            return taxaMedia;
        }

        public double getValorTotalTaxas() {
            return valorTotalTaxas;
        }
    }
}

