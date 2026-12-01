# Padrões de Projeto – Corrida de Fórmula 1 com NATS JetStream

**Aluno:** [NOME COMPLETO] — **Matrícula:** [MATRÍCULA]

## 1. Domínio e tecnologia
O domínio é uma **corrida de Fórmula 1**: pilotos, equipes, pneus e voltas. Cada volta concluída gera um evento (`LapEvent`) publicado em um *stream* do **NATS JetStream** (subject `f1.lap`, armazenamento em arquivo). Um *consumer* pull durável lê os eventos, confirma cada um com *ack* e os entrega a observadores que calculam a classificação e a volta mais rápida. O JetStream garante persistência e reentrega: se o processador cair, as voltas não se perdem.

## 2. Padrões utilizados

### Singleton (criacional) – `NatsConnection`
- **Aplicabilidade:** quando deve existir exatamente uma instância de um recurso compartilhado e com ponto global de acesso.
- **Justificativa:** a conexão com o NATS é cara e deve ser única por aplicação. O Singleton (inicialização preguiçosa, *double-checked locking* e `volatile`) evita várias conexões e centraliza a configuração (`NATS_URL`).

### Builder (criacional) – `LapEvent.Builder`
- **Aplicabilidade:** construção passo a passo de objetos com muitos atributos, alguns opcionais, e que exigem validação.
- **Justificativa:** `LapEvent` tem cinco atributos e regras (piloto e equipe obrigatórios, tempo > 0). O Builder deixa a criação legível (`driver(..).team(..).lap(..)`), mantém o objeto imutável e valida tudo no `build()`.

### Facade (estrutural) – `RaceEventBus`
- **Aplicabilidade:** oferecer uma interface simples para um subsistema complexo.
- **Justificativa:** usar o JetStream envolve gerenciar stream, publicar com opções, criar consumer durável, buscar lotes e dar ack. A Facade reduz isso a `publishLap()`, `subscribe()` e `consumeAll()`, isolando a aplicação da API do `jnats` e facilitando trocar a tecnologia.

### Observer (comportamental) – `LapObserver`
- **Aplicabilidade:** quando a mudança em um objeto deve ser comunicada a vários outros, sem acoplamento forte.
- **Justificativa:** cada volta recebida deve atualizar a classificação (`LeaderboardObserver`) e verificar a melhor volta (`FastestLapObserver`). Novos comportamentos (alertas de pit stop, telemetria) entram apenas implementando a interface, sem alterar o `RaceEventBus`.

## 3. Diagrama de classes
```mermaid
classDiagram
    class NatsConnection {
        -instance: NatsConnection$
        +getInstance() NatsConnection$
        +get() Connection
    }
    class LapEvent {
        -driver, team, lap, lapTimeMs, tyre
        +builder() Builder$
    }
    class Builder {
        +driver() Builder
        +team() Builder
        +lap() Builder
        +build() LapEvent
    }
    class RaceEventBus {
        +publishLap(LapEvent)
        +subscribe(LapObserver)
        +consumeAll() int
    }
    class LapObserver {
        <<interface>>
        +onLap(LapEvent)
        +onRaceFinished()
    }
    class LeaderboardObserver
    class FastestLapObserver
    LapEvent *-- Builder
    RaceEventBus ..> NatsConnection : usa
    RaceEventBus o-- LapObserver
    LapObserver <|.. LeaderboardObserver
    LapObserver <|.. FastestLapObserver
    RaceEventBus ..> LapEvent
```

## 4. Fluxo
`Main` → Builder cria `LapEvent` → `RaceEventBus` (Facade) publica em `f1.lap` via conexão Singleton → JetStream persiste → consumer durável lê, notifica os Observers e dá ack.
