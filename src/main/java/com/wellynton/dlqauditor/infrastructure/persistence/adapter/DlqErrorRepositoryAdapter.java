package com.wellynton.dlqauditor.infrastructure.persistence.adapter;

import com.wellynton.dlqauditor.domain.model.DlqError;
import com.wellynton.dlqauditor.domain.ports.out.DlqErrorRepositoryPort;
import com.wellynton.dlqauditor.infrastructure.persistence.entity.DlqErrorEntity;
import com.wellynton.dlqauditor.infrastructure.persistence.repository.JpaDlqErrorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Adapter de saída (Output Adapter) que implementa {@link DlqErrorRepositoryPort}.
 *
 * <p>Faz a ponte entre o domínio e a persistência JPA:
 * converte o agregado {@link DlqError} em {@link DlqErrorEntity} e delega
 * ao {@link JpaDlqErrorRepository}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DlqErrorRepositoryAdapter implements DlqErrorRepositoryPort {

    private final JpaDlqErrorRepository jpaRepository;

    @Override
    public void save(DlqError dlqError) {
        DlqErrorEntity entity = toEntity(dlqError);
        jpaRepository.save(entity);
        log.debug("DlqError persistido com sucesso. errorId={}", entity.getErrorId());
    }

    // ------------------------------------------------------------------ mapping

    private DlqErrorEntity toEntity(DlqError domain) {
        return DlqErrorEntity.builder()
                .errorId(domain.getErrorId())
                .queueName(domain.getQueueName())
                .payload(domain.getPayload())
                .timestamp(domain.getTimestamp())
                .status(domain.getStatus())
                .severity(domain.getSeverity())
                .build();
    }
}
