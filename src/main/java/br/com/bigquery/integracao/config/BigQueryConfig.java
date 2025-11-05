package br.com.bigquery.integracao.config;

import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQueryOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;

@Slf4j
@Configuration
public class BigQueryConfig {

    @Value("${gcp.project-id}")
    private String projectId;

    @Value("${gcp.bigquery.credentials.location:}")
    private String credentialsLocation;

    @Bean
    public BigQuery bigQuery() {
        try {
            BigQueryOptions.Builder builder = BigQueryOptions.newBuilder()
                    .setProjectId(projectId);

            if (credentialsLocation != null && !credentialsLocation.isEmpty()) {
                log.info("Carregando credenciais do arquivo: {}", credentialsLocation);
                builder.setCredentials(
                        com.google.auth.oauth2.GoogleCredentials.fromStream(
                                new FileInputStream(credentialsLocation)
                        )
                );
            } else {
                log.info("Usando credenciais padrão do ambiente (Application Default Credentials)");
            }

            BigQuery bigQuery = builder.build().getService();
            log.info("BigQuery configurado com sucesso para o projeto: {}", projectId);
            return bigQuery;
        } catch (IOException e) {
            log.error("Erro ao configurar BigQuery: {}", e.getMessage(), e);
            throw new RuntimeException("Falha ao configurar BigQuery", e);
        }
    }
}

