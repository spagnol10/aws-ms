package com.wellynton.dlqauditor.domain.ports.in;

/**
 * Input Port — contrato que expõe o caso de uso de processamento de mensagens da DLQ.
 * A camada de infraestrutura (consumer SQS) depende APENAS desta interface.
 */
public interface ProcessDlqMessageInputPort {

    /**
     * Processa uma mensagem recebida da DLQ.
     *
     * @param rawPayload payload JSON bruto da mensagem
     * @param queueName  nome da fila de origem
     */
    void process(String rawPayload, String queueName);
}
