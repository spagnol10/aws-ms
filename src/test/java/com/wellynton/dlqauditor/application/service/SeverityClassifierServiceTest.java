package com.wellynton.dlqauditor.application.service;

import com.wellynton.dlqauditor.domain.enums.Severity;
import com.wellynton.dlqauditor.domain.model.OrderEvent;
import com.wellynton.dlqauditor.domain.model.OrderItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SeverityClassifierService — classificação de severidade")
class SeverityClassifierServiceTest {

    private SeverityClassifierService classifierService;

    @BeforeEach
    void setUp() {
        classifierService = new SeverityClassifierService();
    }

    // ------------------------------------------------------------------ HIGH

    @Test
    @DisplayName("deve retornar HIGH quando a soma dos amounts for maior que 100")
    void shouldReturnHighWhenTotalAmountIsGreaterThan100() {
        OrderEvent event = buildEvent(List.of(
                new OrderItem(1, 60),
                new OrderItem(2, 50)  // total = 110
        ));

        Severity result = classifierService.classify(event);

        assertThat(result).isEqualTo(Severity.HIGH);
    }

    @Test
    @DisplayName("deve retornar HIGH quando a soma dos amounts for exatamente 101")
    void shouldReturnHighWhenTotalAmountIsExactly101() {
        OrderEvent event = buildEvent(List.of(
                new OrderItem(1, 101) // total = 101
        ));

        Severity result = classifierService.classify(event);

        assertThat(result).isEqualTo(Severity.HIGH);
    }

    // ------------------------------------------------------------------ MEDIUM

    @Test
    @DisplayName("deve retornar MEDIUM quando a soma dos amounts for exatamente 100")
    void shouldReturnMediumWhenTotalAmountIsExactly100() {
        OrderEvent event = buildEvent(List.of(
                new OrderItem(1, 100) // total = 100
        ));

        Severity result = classifierService.classify(event);

        assertThat(result).isEqualTo(Severity.MEDIUM);
    }

    @Test
    @DisplayName("deve retornar MEDIUM quando a soma dos amounts for exatamente 50")
    void shouldReturnMediumWhenTotalAmountIsExactly50() {
        OrderEvent event = buildEvent(List.of(
                new OrderItem(1, 25),
                new OrderItem(2, 25)  // total = 50
        ));

        Severity result = classifierService.classify(event);

        assertThat(result).isEqualTo(Severity.MEDIUM);
    }

    @Test
    @DisplayName("deve retornar MEDIUM quando a soma dos amounts estiver entre 50 e 100")
    void shouldReturnMediumWhenTotalAmountIsBetween50And100() {
        OrderEvent event = buildEvent(List.of(
                new OrderItem(1, 30),
                new OrderItem(2, 45)  // total = 75
        ));

        Severity result = classifierService.classify(event);

        assertThat(result).isEqualTo(Severity.MEDIUM);
    }

    // ------------------------------------------------------------------ LOW

    @Test
    @DisplayName("deve retornar LOW quando a soma dos amounts for menor que 50")
    void shouldReturnLowWhenTotalAmountIsLessThan50() {
        OrderEvent event = buildEvent(List.of(
                new OrderItem(1, 5),
                new OrderItem(2, 3)  // total = 8
        ));

        Severity result = classifierService.classify(event);

        assertThat(result).isEqualTo(Severity.LOW);
    }

    @Test
    @DisplayName("deve retornar LOW quando a lista de itens estiver vazia")
    void shouldReturnLowWhenOrderItemsIsEmpty() {
        OrderEvent event = buildEvent(List.of());

        Severity result = classifierService.classify(event);

        assertThat(result).isEqualTo(Severity.LOW);
    }

    @Test
    @DisplayName("deve retornar LOW quando a lista de itens for nula")
    void shouldReturnLowWhenOrderItemsIsNull() {
        OrderEvent event = buildEvent(null);

        Severity result = classifierService.classify(event);

        assertThat(result).isEqualTo(Severity.LOW);
    }

    // ------------------------------------------------------------------ helper

    private OrderEvent buildEvent(List<OrderItem> items) {
        return new OrderEvent("80010000", 1L, items, "SQS_QUEUE", Instant.now());
    }
}
