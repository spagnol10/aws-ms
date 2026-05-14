package com.wellynton.dlqauditor.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.awspring.cloud.sqs.config.SqsMessageListenerContainerFactory;
import io.awspring.cloud.sqs.listener.acknowledgement.handler.AcknowledgementMode;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;

/**
 * Configuração da integração com AWS SQS.
 *
 * <p>Define:
 * <ul>
 *   <li>Factory do listener container com acknowledgement ON_SUCCESS</li>
 *   <li>ObjectMapper com suporte a Java Time (Instant)</li>
 * </ul>
 *
 * <p>O acknowledgement ON_SUCCESS garante que a mensagem seja removida
 * da DLQ SOMENTE após o processamento bem-sucedido.
 *
 * <p>Não é carregada no perfil {@code local} (sem AWS disponível).
 */
@Configuration
@Profile("!local")
public class AwsSqsConfig {

    /**
     * Configura o listener container para remover a mensagem da fila
     * apenas após o processamento ser concluído com sucesso (sem exceção).
     */
    @Bean
    public SqsMessageListenerContainerFactory<Object> defaultSqsListenerContainerFactory(
            SqsAsyncClient sqsAsyncClient) {

        return SqsMessageListenerContainerFactory
                .builder()
                .configure(options -> options
                        .acknowledgementMode(AcknowledgementMode.ON_SUCCESS)
                )
                .sqsAsyncClient(sqsAsyncClient)
                .build();
    }

    /**
     * ObjectMapper configurado para lidar com {@link java.time.Instant}
     * e demais tipos do java.time.
     */
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
}
