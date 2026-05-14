# servico_auditor_dlq

Microsserviço responsável por consumir mensagens de uma **AWS SQS Dead Letter Queue (DLQ)**, classificar a severidade do erro e persistir os dados em um banco de auditoria.

---

## Arquitetura

### Por que Hexagonal (Ports and Adapters)?

A **Arquitetura Hexagonal** foi escolhida por garantir:

| Vantagem | Descrição |
|---|---|
| **Desacoplamento** | O domínio não conhece Spring, JPA, AWS ou SQS |
| **Testabilidade** | A lógica de negócio é testada sem nenhuma infraestrutura |
| **Manutenção** | Trocar SQS por Kafka, ou H2 por PostgreSQL, não afeta o domínio |
| **SRP** | Cada classe tem uma única razão para mudar |
| **Clareza de intenção** | Ports descrevem o que o sistema faz; Adapters descrevem como |

---

## Estrutura de Pastas

```
src/main/java/com/wellynton/dlqauditor
│
├── DlqAuditorApplication.java              # Entry point Spring Boot
│
├── domain/                                 # Núcleo — sem dependências externas
│   ├── enums/
│   │   ├── ErrorStatus.java                # Status do erro auditado
│   │   └── Severity.java                  # Classificação: HIGH / MEDIUM / LOW
│   ├── model/
│   │   ├── DlqError.java                  # Agregado de domínio
│   │   ├── OrderEvent.java                # Evento de pedido da DLQ (record)
│   │   └── OrderItem.java                 # Item do pedido (record)
│   └── ports/
│       ├── in/
│       │   └── ProcessDlqMessageInputPort.java   # Contrato do caso de uso
│       └── out/
│           └── DlqErrorRepositoryPort.java        # Contrato de persistência
│
├── application/                            # Orquestração — depende só do domínio
│   ├── service/
│   │   └── SeverityClassifierService.java  # Regra de classificação de severidade
│   └── usecase/
│       └── ProcessDlqMessageUseCase.java   # Caso de uso principal
│
└── infrastructure/                         # Detalhes técnicos — Spring, JPA, AWS
    ├── aws/
    │   └── DlqConsumer.java               # @SqsListener — adapter de entrada
    ├── config/
    │   └── AwsSqsConfig.java              # Configuração SQS + ObjectMapper
    └── persistence/
        ├── entity/
        │   └── DlqErrorEntity.java         # Entidade JPA
        ├── repository/
        │   └── JpaDlqErrorRepository.java  # Spring Data JPA
        └── adapter/
            └── DlqErrorRepositoryAdapter.java  # Implementa DlqErrorRepositoryPort
```

---

## Fluxo do Sistema

```
AWS SQS DLQ
     │
     ▼
 DlqConsumer                        [infrastructure/aws]
  @SqsListener                      Recebe mensagem bruta
     │
     ▼
 ProcessDlqMessageInputPort         [domain/ports/in]
  (interface / contrato)
     │
     ▼
 ProcessDlqMessageUseCase           [application/usecase]
  Desserializa OrderEvent
     │
     ▼
 SeverityClassifierService          [application/service]
  Soma amounts → HIGH / MEDIUM / LOW
     │
     ▼
 DlqError.create(...)               [domain/model]
  Cria agregado com UUID + Instant
     │
     ▼
 DlqErrorRepositoryPort             [domain/ports/out]
  (interface / contrato)
     │
     ▼
 DlqErrorRepositoryAdapter          [infrastructure/persistence/adapter]
  Converte DlqError → DlqErrorEntity
     │
     ▼
 JpaDlqErrorRepository              [infrastructure/persistence/repository]
  Persiste no banco via Spring Data JPA
     │
     ▼
 H2 Database — tabela dlq_errors
     │
     ▼
 ACK → SQS remove mensagem da DLQ   (somente após sucesso)
```

---

## Regra de Severidade

| Condição (soma total dos amounts) | Severidade |
|---|---|
| > 100 | `HIGH` |
| ≥ 50 e ≤ 100 | `MEDIUM` |
| < 50 | `LOW` |

---

## Payload da DLQ

```json
{
  "zipCode": "80010000",
  "customerId": 1,
  "orderItems": [
    { "sku": 1, "amount": 5 },
    { "sku": 2, "amount": 3 }
  ],
  "origin": "SQS_QUEUE",
  "occurredAt": "2024-05-20T14:30:00Z"
}
```

---

## Campos Persistidos

| Campo | Tipo | Descrição |
|---|---|---|
| `error_id` | UUID | Gerado automaticamente pelo serviço |
| `queue_name` | VARCHAR | Nome da DLQ de origem |
| `payload` | TEXT | JSON bruto da mensagem |
| `timestamp` | TIMESTAMP | Momento do processamento |
| `status` | VARCHAR | `PENDING_ANALYSIS` |
| `severity` | VARCHAR | `HIGH`, `MEDIUM` ou `LOW` |

---

## Pré-requisitos

- Java 21
- Maven 3.9+
- Variáveis de ambiente AWS configuradas:

```bash
export AWS_ACCESS_KEY=sua_access_key
export AWS_SECRET_KEY=sua_secret_key
```

> **Modo local (LocalStack):** Configure `cloud.aws.endpoint` no `application.yml` para apontar para `http://localhost:4566`.

---

## Como Rodar

```bash
mvn clean install
mvn spring-boot:run
```

---

## H2 Console

Acesse o banco em memória via browser:

```
http://localhost:8080/h2-console
```

Configurações:
- **JDBC URL:** `jdbc:h2:mem:dlqdb`
- **Username:** `sa`
- **Password:** *(vazio)*

---

## Query SQL

```sql
SELECT * FROM DLQ_ERRORS;
```

---

## Testes

```bash
mvn test
```

Cobertura:

| Classe | Tipo |
|---|---|
| `SeverityClassifierServiceTest` | Unitário (sem mocks) |
| `ProcessDlqMessageUseCaseTest` | Unitário (Mockito) |

---

## Tecnologias

- Java 21
- Spring Boot 3.3.5
- Spring Data JPA
- Spring Cloud AWS SQS 3.1.1
- H2 Database
- Lombok
- JUnit 5 + Mockito
- Maven
