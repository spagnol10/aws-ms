package com.wellynton.dlqauditor.infrastructure.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wellynton.dlqauditor.domain.ports.in.ProcessDlqMessageInputPort;
import com.wellynton.dlqauditor.infrastructure.persistence.repository.JpaDlqErrorRepository;
import com.wellynton.dlqauditor.infrastructure.web.dto.SimulateDlqRequest;
import com.wellynton.dlqauditor.infrastructure.web.dto.SimulateDlqResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller REST para simular o recebimento de mensagens da DLQ
 * em ambiente local (sem AWS SQS disponível).
 *
 * <p>Endpoints disponíveis:
 * <ul>
 *   <li>POST /simulate/dlq    — envia uma mensagem e persiste</li>
 *   <li>GET  /simulate/errors — lista todos os erros auditados</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/simulate")
@RequiredArgsConstructor
public class DlqSimulatorController {

    private final ProcessDlqMessageInputPort processUseCase;
    private final JpaDlqErrorRepository      repository;
    private final ObjectMapper               objectMapper;

    @Value("${queue.dlq-name}")
    private String dlqName;

    /**
     * Simula uma mensagem chegando da DLQ.
     * Converte o body para JSON bruto e aciona o UseCase — fluxo idêntico ao real.
     */
    @PostMapping("/dlq")
    public ResponseEntity<SimulateDlqResponse> simulate(@RequestBody SimulateDlqRequest request) {
        log.info("Simulando mensagem DLQ via HTTP");

        String rawPayload = toJson(request);
        processUseCase.process(rawPayload, dlqName);

        // Busca o registro mais recente para montar a resposta
        var saved = repository.findAll().stream()
                .max((a, b) -> a.getTimestamp().compareTo(b.getTimestamp()))
                .orElseThrow();

        var response = new SimulateDlqResponse(
                saved.getErrorId(),
                saved.getQueueName(),
                saved.getSeverity(),
                saved.getStatus(),
                saved.getTimestamp(),
                "Mensagem processada e auditada com sucesso!"
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Lista todos os erros auditados no banco H2.
     */
    @GetMapping("/errors")
    public ResponseEntity<List<Map<String, Object>>> listErrors() {
        var errors = repository.findAll().stream()
                .map(e -> Map.<String, Object>of(
                        "errorId",   e.getErrorId().toString(),
                        "queueName", e.getQueueName(),
                        "severity",  e.getSeverity().name(),
                        "status",    e.getStatus().name(),
                        "timestamp", e.getTimestamp().toString(),
                        "payload",   e.getPayload()
                ))
                .toList();
        return ResponseEntity.ok(errors);
    }

    // ------------------------------------------------------------------ private

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao serializar request: " + e.getMessage(), e);
        }
    }
}
