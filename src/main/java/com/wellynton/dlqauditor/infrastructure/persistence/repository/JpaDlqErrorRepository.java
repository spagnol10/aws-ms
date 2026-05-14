package com.wellynton.dlqauditor.infrastructure.persistence.repository;

import com.wellynton.dlqauditor.infrastructure.persistence.entity.DlqErrorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositório Spring Data JPA para a entidade {@link DlqErrorEntity}.
 * Pertence exclusivamente à camada de infraestrutura.
 */
@Repository
public interface JpaDlqErrorRepository extends JpaRepository<DlqErrorEntity, UUID> {
}
