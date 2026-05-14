package com.wellynton.dlqauditor.application.usecase;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.wellynton.dlqauditor.application.service.SeverityClassifierService;
import com.wellynton.dlqauditor.domain.enums.Severity;
import com.wellynton.dlqauditor.domain.model.DlqError;
import com.wellynton.dlqauditor.domain.ports.out.DlqErrorRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProcessDlqMessageUseCase — fluxo de processamento")
class ProcessDlqMessageUseCaseTest {

    @Mock
    private DlqErrorRepositoryPort repository;

    private ProcessDlqMessageUseCase useCase;

    private static final String QUEUE_NAME = "T0XN_wellynton_dlq";

    private static final String PAYLOAD_HIGH = """
            {
              "zipCode": "80010000",
              "customerId": 1,
              "orderItems": [
                {"sku": 1, "amount": 60},
                {"sku": 2, "amount": 50}
              ],
              "origin": "SQS_QUEUE",
              "occurredAt": "2024-05-20T14:30:00Z"
            }
            """;

    private static final String PAYLOAD_LOW = """
            {
              "zipCode": "80010000",
              "customerId": 2,
              "orderItems": [
                {"sku": 1, "amount": 5},
                {"sku": 2, "amount": 3}
              ],
              "origin": "SQS_QUEUE",
              "occurredAt": "2024-05-20T14:30:00Z"
            }
            """;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        useCase = new ProcessDlqMessageUseCase(
                new SeverityClassifierService(),
                repository,
                objectMapper
        );
    }

    @Test
    @DisplayName("deve persistir DlqError com severidade HIGH para amounts > 100")
    void shouldPersistDlqErrorWithHighSeverity() {
        useCase.process(PAYLOAD_HIGH, QUEUE_NAME);

        ArgumentCaptor<DlqError> captor = ArgumentCaptor.forClass(DlqError.class);
        verify(repository, times(1)).save(captor.capture());

        DlqError saved = captor.getValue();
        assertThat(saved.getSeverity()).isEqualTo(Severity.HIGH);
        assertThat(saved.getQueueName()).isEqualTo(QUEUE_NAME);
        assertThat(saved.getPayload()).isEqualTo(PAYLOAD_HIGH);
        assertThat(saved.getErrorId()).isNotNull();
        assertThat(saved.getTimestamp()).isNotNull();
        assertThat(saved.getStatus()).isNotNull();
    }

    @Test
    @DisplayName("deve persistir DlqError com severidade LOW para amounts < 50")
    void shouldPersistDlqErrorWithLowSeverity() {
        useCase.process(PAYLOAD_LOW, QUEUE_NAME);

        ArgumentCaptor<DlqError> captor = ArgumentCaptor.forClass(DlqError.class);
        verify(repository, times(1)).save(captor.capture());

        DlqError saved = captor.getValue();
        assertThat(saved.getSeverity()).isEqualTo(Severity.LOW);
    }

    @Test
    @DisplayName("deve chamar repository exatamente uma vez por mensagem")
    void shouldCallRepositoryExactlyOnce() {
        useCase.process(PAYLOAD_LOW, QUEUE_NAME);
        verify(repository, times(1)).save(any(DlqError.class));
    }

    @Test
    @DisplayName("deve lançar IllegalArgumentException para payload JSON inválido")
    void shouldThrowExceptionForInvalidPayload() {
        String invalidPayload = "{ PAYLOAD_INVALIDO }";

        assertThatThrownBy(() -> useCase.process(invalidPayload, QUEUE_NAME))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Payload inválido na DLQ");

        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("não deve persistir quando o payload for inválido (garantia de atomicidade)")
    void shouldNotPersistWhenPayloadIsInvalid() {
        assertThatThrownBy(() -> useCase.process("{invalido}", QUEUE_NAME))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repository, never()).save(any());
    }
}
