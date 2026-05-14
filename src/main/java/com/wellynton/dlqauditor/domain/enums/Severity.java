package com.wellynton.dlqauditor.domain.enums;

/**
 * Severidade da mensagem com falha na DLQ.
 * Classificada com base na soma total dos amounts dos itens do pedido.
 */
public enum Severity {

    /** Soma de amounts > 100 */
    HIGH,

    /** Soma de amounts entre 50 e 100 (inclusive) */
    MEDIUM,

    /** Soma de amounts < 50 */
    LOW
}
