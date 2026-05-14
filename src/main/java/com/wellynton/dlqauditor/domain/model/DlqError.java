package com.wellynton.dlqauditor.domain.model;

import com.wellynton.dlqauditor.domain.enums.ErrorStatus;
import com.wellynton.dlqauditor.domain.enums.Severity;

import java.time.Instant;
import java.util.UUID;

/**
 * Agregado de domínio que representa um erro auditado da DLQ.
 * Contém toda a informação necessária para registro e análise posterior.
 * Domínio puro — sem dependências de framework, JPA ou AWS.
 */
public class DlqError {

    private final UUID errorId;
    private final String queueName;
    private final String payload;
    private final Instant timestamp;
    private final ErrorStatus status;
    private final Severity severity;

    private DlqError(Builder builder) {
        this.errorId   = builder.errorId;
        this.queueName = builder.queueName;
        this.payload   = builder.payload;
        this.timestamp = builder.timestamp;
        this.status    = builder.status;
        this.severity  = builder.severity;
    }

    // ------------------------------------------------------------------ factory

    /**
     * Cria um novo erro de auditoria com UUID gerado automaticamente,
     * timestamp atual e status inicial {@link ErrorStatus#PENDING_ANALYSIS}.
     */
    public static DlqError create(String queueName, String payload, Severity severity) {
        return new Builder()
                .errorId(UUID.randomUUID())
                .queueName(queueName)
                .payload(payload)
                .timestamp(Instant.now())
                .status(ErrorStatus.PENDING_ANALYSIS)
                .severity(severity)
                .build();
    }

    // ------------------------------------------------------------------ getters

    public UUID getErrorId()      { return errorId;   }
    public String getQueueName()  { return queueName; }
    public String getPayload()    { return payload;   }
    public Instant getTimestamp() { return timestamp; }
    public ErrorStatus getStatus() { return status;  }
    public Severity getSeverity() { return severity; }

    // ------------------------------------------------------------------ builder

    public static final class Builder {
        private UUID errorId;
        private String queueName;
        private String payload;
        private Instant timestamp;
        private ErrorStatus status;
        private Severity severity;

        public Builder errorId(UUID errorId)         { this.errorId   = errorId;   return this; }
        public Builder queueName(String queueName)   { this.queueName = queueName; return this; }
        public Builder payload(String payload)       { this.payload   = payload;   return this; }
        public Builder timestamp(Instant timestamp)  { this.timestamp = timestamp; return this; }
        public Builder status(ErrorStatus status)    { this.status    = status;    return this; }
        public Builder severity(Severity severity)   { this.severity  = severity;  return this; }

        public DlqError build() { return new DlqError(this); }
    }
}
