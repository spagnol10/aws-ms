package com.wellynton.dlqauditor.application.usecase;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wellynton.dlqauditor.application.service.SeverityClassifierService;
import com.wellynton.dlqauditor.domain.enums.Severity;
import com.wellynton.dlqauditor.domain.model.DlqError;
import com.wellynton.dlqauditor.domain.model.OrderEvent;
import com.wellynton.dlqauditor.domain.ports.in.ProcessDlqMessageInputPort;
import com.wellynton.dlqauditor.domain.ports.out.DlqErrorRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Caso de uso: Processar mensagem da DLQ.
 *
 * <p>Orquestra o fluxo completo:
 * <ol>
 *   <li>Desserializa o payload JSON em {@link OrderEvent}</li>
 *   <li>Classifica a severidade via {@link SeverityClassifierService}</li>
 *   <li>Cria o agregado {@link DlqError}</li>
 *   <li>Persiste via {@link DlqErrorRepositoryPort}</li>
 * </ol>
 *
 * <p>Implementa {@link ProcessDlqMessageInputPort} — contrato da porta de entrada.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessDlqMessageUseCase implements ProcessDlqMessageInputPort {

    private final SeverityClassifierService severityClassifier;
    private final DlqErrorRepositoryPort    repository;
    private final ObjectMapper              objectMapper;

    @Override
    public void process(String rawPayload, String queueName) {
        log.info("Processando mensagem da DLQ [{}]", queueName);

        OrderEvent event = deserialize(rawPayload);
        Severity severity = severityClassifier.classify(event);

        DlqError dlqError = DlqError.create(queueName, rawPayload, severity);
        repository.save(dlqError);

        log.info("Mensagem auditada com sucesso. errorId={} severity={}", dlqError.getErrorId(), severity);
    }

    // ------------------------------------------------------------------ private

    private OrderEvent deserialize(String rawPayload) {
        try {
            return objectMapper.readValue(rawPayload, OrderEvent.class);
        } catch (Exception ex) {
            log.error("Falha ao desserializar payload da DLQ: {}", ex.getMessage());
            throw new IllegalArgumentException("Payload inválido na DLQ: " + ex.getMessage(), ex);
        }
    }
}
