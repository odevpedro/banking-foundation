# Backlog — banking-foundation

> Registro vivo do progresso do projeto. Atualizado a cada mudança de estado de uma funcionalidade.
> **Última atualização:** 2026-06-23

---

## Sobre o Projeto

Framework corporativo agnóstico para aplicações Spring Boot. Fornece audit, security, observability, web utilities e auto-configuração via starter. Consumido por aplicações como o `digital-onboarding`.

**Versão atual:** `1.0.0-SNAPSHOT`
**Repositório:** [github.com/odevpedro/banking-foundation](https://github.com/odevpedro/banking-foundation)
**Stack principal:** Java 17, Spring Boot 3.2.5, Maven

---

## Legenda

| Símbolo | Significado |
|---------|-------------|
| `[ ]`   | Pendente |
| `[~]`   | Em andamento |
| `[x]`   | Concluído |

---

## Em Andamento

<!-- Nenhum item em andamento no momento -->

---

## Pendentes

- `[x]` **Idempotency Filter** — Entidade JPA + filtro com TTL configurável | 2026-06-23 | `banking-foundation-web`
- `[x]` **Outbox Pattern** — Entidade `OutboxEvent`, `OutboxPublisher` e `OutboxProcessor` com scheduler | 2026-06-23 | `banking-foundation-web`
- `[ ]` **Spring Cloud OpenFeign integration** — Configuração padrão para Feign clients com correlation ID propagation
- `[ ]` **DTOs de paginação** — `PageResponse<T>` com metadados padronizados
- `[ ]` **Testcontainers base** — `@FoundationIntegrationTest` com PostgreSQL + MinIO pré-configurados
- `[ ]` **@Version + createdBy/updatedBy** — Estender auditoria com usuário e optimistic locking
- `[ ]` **Distributed tracing** — Integração com OpenTelemetry para tracing distribuído entre serviços

---

## Concluídas

| Feature | Data | Módulo |
|---------|------|--------|
| `[x]` Estrutura multi-module Maven | 2026-06-23 | `pom.xml` raiz |
| `[x]` Core — constantes, CorrelationIdHolder, ApiResponse, FoundationException | 2026-06-23 | `banking-foundation-core` |
| `[x]` Web — CorrelationIdFilter, GlobalExceptionHandler, JacksonConfig, CorsConfig | 2026-06-23 | `banking-foundation-web` |
| `[x]` Security — JWT Token Provider, Authentication Filter, Security Config | 2026-06-23 | `banking-foundation-security` |
| `[x]` Audit JPA — @Auditable, AuditListener, AuditEntity | 2026-06-23 | `banking-foundation-audit-jpa` |
| `[x]` Observability — CorrelationIdMdcFilter, MeterRegistryCustomizer | 2026-06-23 | `banking-foundation-observability` |
| `[x]` Test Support — @FoundationTest | 2026-06-23 | `banking-foundation-test-support` |
| `[x]` Auto-configuration condicional | 2026-06-23 | `banking-foundation-spring-boot-autoconfigure` |
| `[x]` Starter POM agregador | 2026-06-23 | `banking-foundation-spring-boot-starter` |
| `[x]` Idempotency Filter | 2026-06-23 | `banking-foundation-web` |
| `[x]` Outbox Pattern | 2026-06-23 | `banking-foundation-web` |
| `[x]` Publicar no GitHub Packages | 2026-06-23 | `.github/workflows/publish.yml` |
| `[x]` Prometheus + Actuator no starter | 2026-06-23 | `banking-foundation-spring-boot-starter` |
| `[x]` OutboxEventHandler SPI — interface para message broker | 2026-06-23 | `banking-foundation-web` |

---

## Bugs Conhecidos

Nenhum bug identificado até o momento.

---

## Notas & Decisões Pendentes

- `[DECIDIDO]` Idempotency e outbox ficam no módulo `web` por enquanto. Se houver necessidade de suporte reativo, extrair para módulo próprio
- Avaliar necessidade de suporte a WebFlux (reativo) além do Servlet

---

## Histórico de Versões

| Versão | Data | Principais entregas |
|--------|------|---------------------|
| `1.0.0-SNAPSHOT` | 2026-06-23 | Estrutura completa do framework com 8 módulos, auto-configuração e starter |
