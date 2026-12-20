# ADR 001 · Quando concluir um evento da outbox

## Contexto

Um evento pode ter vários consumidores locais. Concluir um evento sem consumidores descartaria a oportunidade de entrega quando um consumidor fosse registrado. Se um consumidor falhar depois de outro ter executado um efeito externo, a próxima tentativa poderá repetir esse efeito.

## Decisão

O processador deixa o evento pendente até que todos os consumidores concluam. A próxima execução pode repetir a entrega. Cada consumidor deve tratar o identificador do evento como chave de idempotência e armazenar a deduplicação junto do efeito de negócio quando isso for possível.

```mermaid
flowchart LR
    A[Pendente] --> B{Há consumidores?}
    B -->|Não| A
    B -->|Sim| C[Executar consumidores]
    C -->|Exceção| A
    C -->|Todos concluíram| D[Gravar processedAt]
```

## Limites e validação

A transação local não desfaz um e-mail enviado nem uma chamada HTTP. A execução paralela em múltiplas instâncias exige coordenação adicional. Acompanhe a idade do evento pendente mais antigo e a quantidade de falhas por consumidor.

Execute `mvn -B -ntp verify` com Java 17. A suíte `OutboxProcessorTest` cobre ausência de consumidor, falha temporária e repetição da entrega quando o segundo consumidor falha.
