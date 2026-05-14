package com.wellynton.dlqauditor.domain.model;

import java.time.Instant;
import java.util.List;

/**
 * Evento de pedido recebido da DLQ.
 * Representa o payload bruto desserializado — domínio puro.
 *
 * @param zipCode    CEP do pedido
 * @param customerId identificador do cliente
 * @param orderItems lista de itens do pedido
 * @param origin     origem do evento (ex: SQS_QUEUE)
 * @param occurredAt data/hora em que o evento ocorreu
 */
public record OrderEvent(
        String zipCode,
        Long customerId,
        List<OrderItem> orderItems,
        String origin,
        Instant occurredAt
) {

    /**
     * Retorna a soma total de todos os amounts dos itens do pedido.
     */
    public int totalAmount() {
        if (orderItems == null || orderItems.isEmpty()) {
            return 0;
        }
        return orderItems.stream()
                .mapToInt(OrderItem::amount)
                .sum();
    }
}
