package f1.observer;

import f1.domain.LapEvent;

import java.util.HashMap;
import java.util.Map;

//Tempo e Classificação
public class LeaderboardObserver implements LapObserver {
    private final Map<String, Long> totals = new HashMap<>();

    @Override
    public void onLap(LapEvent e) {
        totals.merge(e.getDriver(), e.getLapTimeMs(), Long::sum);
    }

    @Override
    public void onRaceFinished() {
        System.out.println("\n=== CLASSIFICAÇÃO FINAL ===");
        int[] pos = {1};
        totals.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .forEach(en -> System.out.printf("%dº %-18s %s%n", pos[0]++, en.getKey(), LapEvent.format(en.getValue())));
    }
}
