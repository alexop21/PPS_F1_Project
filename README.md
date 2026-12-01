# Corrida de Fórmula 1 com NATS JetStream (Java)

**Aluno:** Alexandre Oliveira Pontes
**Matéria:** Padrões de Projeto de Software

Aplicação simples que simula voltas de uma corrida de F1. Cada volta é um evento publicado em um *stream* do **NATS JetStream**; um *consumer* durável lê os eventos e notifica observadores que montam a classificação e acompanham a volta mais rápida.

## Padrões de projeto
| Padrão | Tipo | Classe |
|---|---|---|
| Singleton | Criacional | `f1.infra.NatsConnection` |
| Builder | Criacional | `f1.domain.LapEvent.Builder` |
| Facade | Estrutural | `f1.messaging.RaceEventBus` |
| Observer | Comportamental | `f1.observer.LapObserver` (+ `LeaderboardObserver`, `FastestLapObserver`) |

Detalhes em [`doc/padroes.md`](doc/padroes.md).

## Como executar
Requisitos: Java 17+, Maven e Docker.

```bash
docker compose up -d          # sobe o NATS com JetStream
mvn compile exec:java         # executa a aplicação (classe f1.Main)
```

Para inspecionar o stream (opcional):
```bash
docker run --rm -it --network host natsio/nats-box nats stream info F1
```
Para limpar tudo: `docker compose down -v`.
