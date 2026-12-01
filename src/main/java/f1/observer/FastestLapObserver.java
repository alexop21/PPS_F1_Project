package f1.observer;

import f1.domain.LapEvent;

public class FastestLapObserver implements LapObserver {
    private LapEvent best;

    @Override
    public void onLap(LapEvent e) {
        if (best == null || e.getLapTimeMs() < best.getLapTimeMs()) {
            best = e;
            System.out.printf("[VOLTA MAIS RÁPIDA] %s (%s) - volta %d - %s - %s%n",
                    e.getDriver(), e.getTeam(), e.getLap(), e.formattedTime(), e.getTyre());
        }
    }

    @Override
    public void onRaceFinished() {
        if (best != null) {
            System.out.printf("%nMelhor volta da corrida: %s com %s%n", best.getDriver(), best.formattedTime());
        }
    }
}
