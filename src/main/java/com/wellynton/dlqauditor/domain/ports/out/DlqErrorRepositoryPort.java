package com.wellynton.dlqauditor.domain.ports.out;

import com.wellynton.dlqauditor.domain.model.DlqError;

/**
 * Output Port — contrato de persistência do erro auditado.
 * O domínio e a aplicação dependem apenas desta interface;
 * a implementação concreta fica na camada de infraestrutura.
 */
public interface DlqErrorRepositoryPort {

    /**
     * Persiste um erro auditado da DLQ no banco de dados.
     *
     * @param dlqError agregado de domínio a ser persistido
     */
    void save(DlqError dlqError);
}
