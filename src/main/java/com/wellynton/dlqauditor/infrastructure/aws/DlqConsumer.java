package com.wellynton.dlqauditor.infrastructure.aws;

import com.wellynton.dlqauditor.domain.ports.in.ProcessDlqMessageInputPort;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Adapter de entrada (Input Adapter) — Consumer da DLQ no AWS SQS.
 *
 * <p>Responsabilidades ÚNICAS:
 * <ul>
 *   <li>Receber a mensagem do SQS</li>
 *   <li>Delegar ao {@link ProcessDlqMessageInputPort} (caso de uso)</li>
 * </ul>
 *
 * <p>NÃO contém regra de negócio. NÃO manipula o payload diretamente.
 * O acknowledgement (remoção da mensagem) é gerenciado automaticamente
 * pelo container configurado com {@code AcknowledgementMode.ON_SUCCESS}.
 *
 * <p>Não é carregado no perfil {@code local} (sem AWS disponível).
 */
@Slf4j
@Component
@Profile("!local")
@RequiredArgsConstructor
public class DlqConsumer {

    private final ProcessDlqMessageInputPort processUseCase;

    @Value("${queue.dlq-name}")
    private String dlqName;

    /**
     * Escuta a DLQ configurada e delega o processamento ao caso de uso.
     * A mensagem só é removida da fila se este método concluir sem exceção.
     *
     * @param rawPayload payload JSON bruto da mensagem recebida
     */
    @SqsListener("${queue.dlq-name}")
    public void consume(String rawPayload) {
        log.info("Mensagem recebida da DLQ [{}]", dlqName);
        processUseCase.process(rawPayload, dlqName);
    }
}
