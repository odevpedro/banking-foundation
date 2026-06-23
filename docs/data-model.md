# Data Model — banking-foundation

> Este documento descreve as entidades e estruturas de dados definidas pelo framework.
> **Última atualização:** 2026-06-23

---

## 1. AuditEntity

Entidade base abstrata para auditoria JPA. Todas as entidades que estendem `AuditEntity` ganham automaticamente campos de criação e atualização.

| Campo | Tipo | Constraints | Descrição |
|-------|------|-------------|-----------|
| `createdAt` | `LocalDateTime` | `NOT NULL`, `updatable=false` | Data/hora da criação |
| `updatedAt` | `LocalDateTime` | `NOT NULL` | Data/hora da última atualização |

**Relacionamentos:** Nenhum.

**Comportamento:** Os campos são preenchidos automaticamente pelo `AuditListener` via callbacks JPA `@PrePersist` e `@PreUpdate`.

---

## 2. ApiResponse `<T>`

Envelope padronizado de resposta REST.

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `statusCode` | `int` | Código HTTP |
| `error` | `String` (nullable) | Código do erro (presente apenas em respostas de erro) |
| `message` | `String` (nullable) | Mensagem descritiva |
| `data` | `T` (nullable) | Payload da resposta (presente apenas em sucesso) |

---

## 3. IdempotencyKey

Entidade JPA para garantir idempotência de requisições POST/PATCH.

| Campo | Tipo | Constraints | Descrição |
|-------|------|-------------|-----------|
| `key` | `String` | `PK` | Chave de idempotência |
| `responseBody` | `TEXT` | `NOT NULL` | Resposta original armazenada |
| `statusCode` | `int` | `NOT NULL` | Status HTTP da resposta original |
| `createdAt` | `LocalDateTime` | `NOT NULL` | Timestamp da requisição original |
| `expiresAt` | `LocalDateTime` | `NOT NULL` | Data de expiração (TTL configurável) |

**Relacionamentos:** Nenhum.

---

## 4. OutboxEvent

Entidade JPA para transações assíncronas (outbox pattern).

| Campo | Tipo | Constraints | Descrição |
|-------|------|-------------|-----------|
| `id` | `UUID` | `PK`, gerado automaticamente | Identificador único do evento |
| `aggregateType` | `String` | `NOT NULL`, `length=100` | Tipo do agregado (ex: "proposta") |
| `aggregateId` | `String` | `NOT NULL`, `length=64` | ID do agregado |
| `eventType` | `String` | `NOT NULL`, `length=100` | Tipo do evento (ex: "PropostaCriada") |
| `payload` | `TEXT` | `NOT NULL` | Payload JSON do evento |
| `createdAt` | `LocalDateTime` | `NOT NULL` | Timestamp de criação |
| `processedAt` | `LocalDateTime` | nullable | Timestamp de processamento |

**Relacionamentos:** Nenhum.

**Comportamento:** O `OutboxProcessor` (scheduled task) consulta eventos não processados (`processedAt IS NULL`) e os processa em intervalos configuráveis.

---

## 5. Auditoria via @Auditable

A anotação `@Auditable` é aplicada a classes `@Entity` para marcá-las como auditáveis. O `AuditListener` reage aos eventos JPA e persiste os dados de auditoria.

_Nota:_ Em versões futuras, a auditoria será estendida para incluir `createdBy`, `updatedBy` e versionamento otimista (`@Version`).

---

## Decisões de Modelagem (ADR)

### ADR-001 — Uso de `@MappedSuperclass` para AuditEntity

| Campo | Detalhe |
|-------|---------|
| **Status** | Aceita |
| **Data** | 2026-06-23 |
| **Contexto** | Evitar repetição dos campos de auditoria em toda entidade que precisa de rastreamento temporal |
| **Decisão** | `AuditEntity` como `@MappedSuperclass` com `@EntityListeners(AuditListener.class)` |
| **Consequências** | Entidades de negócio estendem `AuditEntity` e herdam os campos; o listener preenche automaticamente sem acoplamento a infraestrutura |

### ADR-002 — ThreadLocal para CorrelationId

| Campo | Detalhe |
|-------|---------|
| **Status** | Aceita |
| **Data** | 2026-06-23 |
| **Contexto** | Propagar correlation ID entre camadas sem poluir assinatura de métodos |
| **Decisão** | `CorrelationIdHolder` com `ThreadLocal<String>` + filtro Servlet que define/limpa a cada requisição |
| **Consequências** | Correlation ID acessível estaticamente em qualquer camada; limpeza garantida via `finally` no filtro |
