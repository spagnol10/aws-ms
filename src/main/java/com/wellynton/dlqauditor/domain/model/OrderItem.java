package com.wellynton.dlqauditor.domain.model;

/**
 * Representa um item do pedido contido na mensagem da DLQ.
 * Domínio puro — sem anotações de framework.
 *
 * @param sku    identificador do produto
 * @param amount quantidade do item no pedido
 */
public record OrderItem(int sku, int amount) {
}
