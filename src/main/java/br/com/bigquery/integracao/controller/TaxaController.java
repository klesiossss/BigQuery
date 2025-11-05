package br.com.bigquery.integracao.controller;

import br.com.bigquery.integracao.service.TaxaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TaxaController {

    private final TaxaService taxaService;

    @PostMapping("/processar-taxas")
    public ResponseEntity<Map<String, Object>> processarTaxas() {
        log.info("Recebida requisição para processar taxas do dia");

        try {
            TaxaService.ProcessamentoResultado resultado = taxaService.processarTaxasDoDia();

            Map<String, Object> response = new HashMap<>();
            response.put("totalTransacoes", resultado.getTotalTransacoes());
            response.put("taxaMedia", String.format("%.2f", resultado.getTaxaMedia()));
            response.put("valorTotalTaxas", String.format("%.2f", resultado.getValorTotalTaxas()));
            response.put("status", "SUCESSO");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erro ao processar taxas: {}", e.getMessage(), e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "ERRO");
            errorResponse.put("mensagem", e.getMessage());

            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}

