# System Feature Flows — banking-foundation

> Registro histórico e incremental dos fluxos internos de cada funcionalidade do framework.
> Este documento cresce a cada nova feature implementada e **nunca tem seções removidas**.

**Última atualização:** 2026-06-23

---

## Índice

- [Visão Geral da Arquitetura](#visão-geral-da-arquitetura)
- [Convenções deste Documento](#convenções-deste-documento)
- [Feature: Correlation ID Propagation](#feature-correlation-id-propagation)
- [Feature: Global Exception Handler](#feature-global-exception-handler)
- [Feature: Jackson Auto-Configuration](#feature-jackson-auto-configuration)
- [Feature: CORS Configuration](#feature-cors-configuration)
- [Feature: JWT Authentication & RBAC](#feature-jwt-authentication--rbac)
- [Feature: Audit JPA](#feature-audit-jpa)
- [Feature: Observability — MDC & Metrics](#feature-observability--mdc--metrics)

---

## Visão Geral da Arquitetura

**Padrão arquitetural:** Framework de infraestrutura com auto-configuração Spring Boot.

**Fluxo global de ativação:**

```
Aplicação (ex: digital-onboarding)
    └── dependency: banking-foundation-spring-boot-starter
            └── banking-foundation-spring-boot-autoconfigure
                    ├── WebAutoConfiguration
                    ├── SecurityAutoConfiguration (condicional)
                    ├── AuditAutoConfiguration (condicional)
                    └── ObservabilityAutoConfiguration
```

**Módulos e responsabilidades:**

| Módulo | Responsabilidade |
|--------|------------------|
| `core` | Constantes, holder, DTOs base, exceções |
| `web` | Filtros, handlers, configurações web |
| `security` | JWT, RBAC, SecurityFilterChain |
| `audit-jpa` | Auditoria JPA automática |
| `observability` | MDC, métricas, tracing |
| `test-support` | Anotações para testes |
| `autoconfigure` | Auto-configuração condicional |
| `starter` | Agregador de dependências |

---

## Convenções deste Documente

- Cada auto-configuração é ativada/desativada via `application.yml` com prefixo `foundation.*`
- Módulos funcionais (security, audit) são `@ConditionalOnProperty` — desligados por padrão
- Módulos de infraestrutura (web, observability) são ligados por padrão

---

## Feature: Correlation ID Propagation

> **Versão:** 1.0.0
> **Implementada em:** 2026-06-23
> **Status:** Concluída

### Resumo

Propaga o header `X-Correlation-Id` recebido na requisição HTTP para todas as camadas da aplicação via `ThreadLocal`, garantindo rastreabilidade ponta a ponta.

### Fluxo Principal

#### 1. Ponto de Entrada

- **Tipo:** HTTP Servlet Filter
- **Arquivo:** `banking-foundation-web/src/main/java/.../filter/CorrelationIdFilter.java`
- **Ordem:** Antes de qualquer processamento do controller

#### 2. Execução

1. Requisição chega ao `CorrelationIdFilter`
2. Lê o header `X-Correlation-Id` (ou gera UUID se ausente)
3. Armazena no `CorrelationIdHolder` (ThreadLocal)
4. Define o mesmo header na resposta HTTP
5. Cadeia de filtros executa
6. Limpa o ThreadLocal no `finally`

#### Decisões Técnicas

| Decisão | Detalhe |
|---------|---------|
| ThreadLocal vs MDC | Holder usa ThreadLocal para desacoplar de SLF4J; o módulo observability faz a ponte com MDC |
| Geração automática | UUID aleatório se cliente não enviar — garante rastreabilidade mesmo sem header |

---

## Feature: Global Exception Handler

> **Versão:** 1.0.0
> **Implementada em:** 2026-06-23
> **Status:** Concluída

### Resumo

Centraliza o tratamento de exceções em `@RestControllerAdvice`, retornando sempre o envelope `ApiResponse`.

### Fluxo Principal

| Exceção | HTTP Status | Código |
|---------|-------------|--------|
| `FoundationException` | `statusCode` da exceção | `errorCode` da exceção |
| `MethodArgumentNotValidException` | `400` | `VALIDATION_ERROR` |
| `Exception` genérica | `500` | `INTERNAL_ERROR` |

---

## Feature: Jackson Auto-Configuration

> **Versão:** 1.0.0
> **Implementada em:** 2026-06-23
> **Status:** Concluída

### Resumo

Configura o `ObjectMapper` do Spring Boot com `JavaTimeModule`, ISO dates e timezone configurável.

**Timezone padrão:** `America/Sao_Paulo`

**Configuração:**
```yaml
foundation:
  web:
    jackson-time-zone: America/Sao_Paulo
```

---

## Feature: CORS Configuration

> **Versão:** 1.0.0
> **Implementada em:** 2026-06-23
> **Status:** Concluída

### Resumo

Fornece `CorsFilter` configurável via `application.yml`.

**Configuração:**
```yaml
foundation:
  web:
    cors-allowed-origins:
      - http://localhost:4200
    cors-allowed-methods:
      - GET
      - POST
      - PUT
      - DELETE
```

---

## Feature: JWT Authentication & RBAC

> **Versão:** 1.0.0
> **Implementada em:** 2026-06-23
> **Status:** Concluída

### Resumo

Autenticação stateless via JWT com suporte a RBAC (roles extraídas do token).

### Pré-requisitos

```yaml
foundation:
  security:
    enabled: true
    jwt-secret: ${JWT_SECRET}
    jwt-validity-in-millis: 3600000
    public-paths:
      - /auth/**
      - /actuator/health
```

### Fluxo Principal

1. Requisição chega com header `Authorization: Bearer <token>`
2. `JwtAuthenticationFilter` extrai e valida o token
3. Se válido: extrai `subject` e `roles`, cria `UsernamePasswordAuthenticationToken`
4. Se inválido: chain continua sem autenticação (401 será retornado pelo Spring Security)
5. `FoundationSecurityConfig` configura `SecurityFilterChain` com session stateless

---

## Feature: Audit JPA

> **Versão:** 1.0.0
> **Implementada em:** 2026-06-23
> **Status:** Concluída

### Resumo

Auditoria automática de entidades JPA com campos `createdAt` / `updatedAt`.

### Como usar

```java
@Entity
@Auditable
public class MinhaEntidade extends AuditEntity {
    // campos de negócio
}
```

### Pré-requisitos

```yaml
foundation:
  audit:
    enabled: true
```

### Fluxo

- `@PrePersist`: define `createdAt` e `updatedAt`
- `@PreUpdate`: atualiza `updatedAt`

---

## Feature: Observability — MDC & Metrics

> **Versão:** 1.0.0
> **Implementada em:** 2026-06-23
> **Status:** Concluída

### Resumo

Disponibiliza o Correlation ID no MDC do SLF4J para logs e configura tags comuns de métricas.

### Fluxo

1. `CorrelationIdMdcFilter` lê do `CorrelationIdHolder` e insere no MDC
2. Todas as logs da requisição incluem `correlationId` no padrão de logging
3. `MeterRegistryCustomizer` adiciona tag `application` a todas as métricas

### Configuração

```yaml
foundation:
  observability:
    mdc-enabled: true
    metrics-enabled: true
    application-name: digital-onboarding

logging:
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%X{correlationId}] %-5level %logger{36} - %msg%n"
```
