package f1;

import f1.domain.LapEvent;
import f1.domain.Tyre;
import f1.messaging.RaceEventBus;
import f1.observer.FastestLapObserver;
import f1.observer.LeaderboardObserver;

import java.util.Random;

public class Main {
    public static void main(String[] args) {
        String[][] grid = {
                {"Carlos Mendes", "Scuderia Azul"},
                {"Lucas Ferrante", "Rosso Racing"},
                {"Ana Beltrami", "Prata Motorsport"}
        };
        int laps = 5;
        Random rnd = new Random(42);

        try (RaceEventBus bus = new RaceEventBus()) {   // Facade
            bus.subscribe(new LeaderboardObserver());   // Observers
            bus.subscribe(new FastestLapObserver());

            System.out.println(">> Publicando voltas no stream F1 do JetStream...");
            for (int lap = 1; lap <= laps; lap++) {
                for (String[] d : grid) {
                    LapEvent event = LapEvent.builder()  // Builder
                            .driver(d[0])
                            .team(d[1])
                            .lap(lap)
                            .lapTimeMs(90_000 + rnd.nextInt(2_500))
                            .tyre(lap <= 3 ? Tyre.MEDIUM : Tyre.SOFT)
                            .build();
                    bus.publishLap(event);
                }
            }

            System.out.println(">> Consumindo eventos (consumer durável) e notificando observadores...\n");
            int total = bus.consumeAll();
            System.out.println("\nEventos processados e confirmados (ack): " + total);
        }
    }
}
