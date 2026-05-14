package com.wellynton.dlqauditor.infrastructure.persistence.entity;

import com.wellynton.dlqauditor.domain.enums.ErrorStatus;
import com.wellynton.dlqauditor.domain.enums.Severity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade JPA que mapeia a tabela {@code dlq_errors}.
 * Pertence exclusivamente à camada de infraestrutura.
 */
@Entity
@Table(name = "dlq_errors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DlqErrorEntity {

    @Id
    @Column(name = "error_id", nullable = false, updatable = false)
    private UUID errorId;

    @Column(name = "queue_name", nullable = false, length = 255)
    private String queueName;

    @Lob
    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ErrorStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 20)
    private Severity severity;
}
