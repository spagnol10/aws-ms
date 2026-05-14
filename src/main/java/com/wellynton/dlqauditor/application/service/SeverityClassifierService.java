package com.wellynton.dlqauditor.application.service;

import com.wellynton.dlqauditor.domain.enums.Severity;
import com.wellynton.dlqauditor.domain.model.OrderEvent;
import org.springframework.stereotype.Service;

/**
 * Serviço de classificação de severidade.
 *
 * <p>Regra de negócio:
 * <ul>
 *   <li>Soma total de amounts &gt; 100  → {@link Severity#HIGH}</li>
 *   <li>Soma total de amounts 50–100   → {@link Severity#MEDIUM}</li>
 *   <li>Soma total de amounts &lt; 50  → {@link Severity#LOW}</li>
 * </ul>
 *
 * <p>A regra vive aqui, na camada de aplicação, e NÃO no consumer.
 */
@Service
public class SeverityClassifierService {

    private static final int HIGH_THRESHOLD   = 100;
    private static final int MEDIUM_THRESHOLD = 50;

    /**
     * Classifica a severidade de um evento de pedido com base
     * na soma total dos amounts de seus itens.
     *
     * @param event evento de pedido extraído do payload da DLQ
     * @return severidade calculada
     */
    public Severity classify(OrderEvent event) {
        int total = event.totalAmount();

        if (total > HIGH_THRESHOLD) {
            return Severity.HIGH;
        }
        if (total >= MEDIUM_THRESHOLD) {
            return Severity.MEDIUM;
        }
        return Severity.LOW;
    }
}
