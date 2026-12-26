# banking-foundation

> Framework corporativo agnóstico para aplicações Spring Boot — fornece audit, security, observability, web utilities e auto-configuração via starter.

[![License](https://img.shields.io/github/license/odevpedro/banking-foundation?style=flat-square)](./LICENSE)
[![Last Commit](https://img.shields.io/github/last-commit/odevpedro/banking-foundation?style=flat-square)](https://github.com/odevpedro/banking-foundation/commits/main)

---

## Sobre o Projeto

O `banking-foundation` centraliza **cross-cutting concerns** que seriam replicadas em cada aplicação do ecossistema (correlation ID, idempotência, outbox, segurança, auditoria, observabilidade). Ao invés de cada microsserviço implementar manualmente esses padrões no pacote `shared/`, uma única dependência do starter resolve.

---

## Stack & Arquitetura

| Camada | Tecnologia |
|--------|------------|
| Runtime | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Build | Maven (multi-module) |
| Auth | JWT (jjwt 0.12.5) + RBAC |
| Persistência | JPA / Hibernate (opcional) |
| Observabilidade | Micrometer + Prometheus + MDC |
| Mensageria | OutboxEventHandler SPI (RabbitMQ, Kafka, etc.) |
| Testes | JUnit 5 |

---

## Módulos

| Módulo | Descrição |
|--------|-----------|
| `banking-foundation-core` | Constantes, `CorrelationIdHolder`, `ApiResponse`, exceções base |
| `banking-foundation-web` | Filtro Correlation ID, ExceptionHandler, Jackson config, CORS |
| `banking-foundation-security` | JWT provider, authentication filter, SecurityFilterChain |
| `banking-foundation-audit-jpa` | `@Auditable`, `AuditListener`, `AuditEntity` |
| `banking-foundation-observability` | MDC filter, métricas com Micrometer |
| `banking-foundation-test-support` | Anotações para slices de teste |
| `banking-foundation-spring-boot-autoconfigure` | Auto-configuração condicional |
| `banking-foundation-spring-boot-starter` | Starter — dependência única |

---

## Como Usar

### Adicionar dependência

```xml
<dependency>
    <groupId>br.com.odevpedro</groupId>
    <artifactId>banking-foundation-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### Configuração mínima

```yaml
foundation:
  security:
    enabled: true
    jwt-secret: ${JWT_SECRET}
```

### Repositório de dependências (consumidores)

Para usar os artefatos publicados no GitHub Packages, adicione o repositório no `pom.xml` do consumidor:

```xml
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/odevpedro/banking-foundation</url>
    </repository>
</repositories>
```

E configure o `~/.m2/settings.xml` com um token de acesso (clássico com escopo `read:packages`):

```xml
<servers>
    <server>
        <id>github</id>
        <username>odevpedro</username>
        <password>${env.GH_PACKAGES_TOKEN}</password>
    </server>
</servers>
```

### Configuração completa

```yaml
foundation:
  web:
    correlation-enabled: true
    cors-allowed-origins:
      - http://localhost:4200
    cors-allowed-methods:
      - GET
      - POST
      - PUT
      - PATCH
      - DELETE
    jackson-time-zone: America/Sao_Paulo
  security:
    enabled: false
    jwt-secret: ${JWT_SECRET}
    jwt-validity-in-millis: 3600000
    header-name: Authorization
    public-paths:
      - /auth/**
      - /actuator/health
  audit:
    enabled: false
  observability:
    mdc-enabled: true
    metrics-enabled: true
    application-name: my-app
```

---

## Build Local

```bash
# Compilar todos os módulos
mvn clean install

# Pular testes
mvn clean install -DskipTests

# Instalar sem o módulo de testes
mvn clean install -pl '!banking-foundation-test-support'
```

---

## Estrutura de Pastas

```
banking-foundation/
├── pom.xml
├── banking-foundation-core/
├── banking-foundation-web/
├── banking-foundation-security/
├── banking-foundation-audit-jpa/
├── banking-foundation-observability/
├── banking-foundation-test-support/
├── banking-foundation-spring-boot-autoconfigure/
├── banking-foundation-spring-boot-starter/
├── docs/
│   ├── data-model.md
│   └── system-feature-flows.md
├── backlog.md
└── README.md
```

---

## Documentação

| Documento | Descrição |
|-----------|-----------|
| [Fluxos das Features](./docs/system-feature-flows.md) | Detalhamento de cada funcionalidade |
| [Modelo de Dados](./docs/data-model.md) | Entidades, campos e ADRs |
| [Backlog](./backlog.md) | Status de desenvolvimento |

---

## Status do Projeto

```
[x] v1.0.0-SNAPSHOT — Estrutura completa do framework
[x] Idempotency Filter
[x] Outbox Pattern (com OutboxEventHandler SPI)
[x] Publicar no GitHub Packages (GitHub Actions)
[x] Prometheus + Actuator no starter
```

---

## Licença

Distribuído sob a licença MIT. Veja [LICENSE](./LICENSE) para mais informações.

## Entrega de eventos e reprocessamento

[Entrega de eventos e reprocessamento](docs/adr-001-outbox.md)
