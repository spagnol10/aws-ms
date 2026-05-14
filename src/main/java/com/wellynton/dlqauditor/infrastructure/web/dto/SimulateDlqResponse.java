package com.wellynton.dlqauditor.infrastructure.web.dto;

import com.wellynton.dlqauditor.domain.enums.ErrorStatus;
import com.wellynton.dlqauditor.domain.enums.Severity;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO de resposta após simular o processamento de uma mensagem da DLQ.
 */
public record SimulateDlqResponse(
        UUID errorId,
        String queueName,
        Severity severity,
        ErrorStatus status,
        Instant timestamp,
        String message
) {}
