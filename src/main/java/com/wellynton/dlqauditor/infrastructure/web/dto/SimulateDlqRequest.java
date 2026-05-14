package com.wellynton.dlqauditor.infrastructure.web.dto;

import java.time.Instant;
import java.util.List;

/**
 * DTO que representa o payload enviado via HTTP para simular
 * uma mensagem recebida da DLQ (ambiente sem AWS).
 */
public record SimulateDlqRequest(
        String zipCode,
        Long customerId,
        List<OrderItemRequest> orderItems,
        String origin,
        Instant occurredAt
) {
    public record OrderItemRequest(int sku, int amount) {}
}
