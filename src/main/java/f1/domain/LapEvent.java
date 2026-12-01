package f1.domain;
public final class LapEvent {
    private final String driver;
    private final String team;
    private final int lap;
    private final long lapTimeMs;
    private final Tyre tyre;

    private LapEvent(Builder b) {
        this.driver = b.driver;
        this.team = b.team;
        this.lap = b.lap;
        this.lapTimeMs = b.lapTimeMs;
        this.tyre = b.tyre;
    }

    public String getDriver() { return driver; }
    public String getTeam() { return team; }
    public int getLap() { return lap; }
    public long getLapTimeMs() { return lapTimeMs; }
    public Tyre getTyre() { return tyre; }

    public String formattedTime() { return format(lapTimeMs); }

    public static String format(long ms) {
        return String.format("%d:%02d.%03d", ms / 60000, (ms / 1000) % 60, ms % 1000);
    }

    //Serialização simples
    public String toPayload() {
        return String.join("|", driver, team, String.valueOf(lap), String.valueOf(lapTimeMs), tyre.name());
    }

    public static LapEvent fromPayload(String payload) {
        String[] p = payload.split("\\|");
        return new Builder().driver(p[0]).team(p[1]).lap(Integer.parseInt(p[2]))
                .lapTimeMs(Long.parseLong(p[3])).tyre(Tyre.valueOf(p[4])).build();
    }
 // Builder
    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private String driver;
        private String team;
        private int lap;
        private long lapTimeMs;
        private Tyre tyre = Tyre.MEDIUM;

        public Builder driver(String driver) { this.driver = driver; return this; }
        public Builder team(String team) { this.team = team; return this; }
        public Builder lap(int lap) { this.lap = lap; return this; }
        public Builder lapTimeMs(long lapTimeMs) { this.lapTimeMs = lapTimeMs; return this; }
        public Builder tyre(Tyre tyre) { this.tyre = tyre; return this; }

        public LapEvent build() {
            if (driver == null || driver.isBlank()) throw new IllegalStateException("Piloto é obrigatório");
            if (team == null || team.isBlank()) throw new IllegalStateException("Equipe é obrigatória");
            if (lap <= 0) throw new IllegalStateException("Número da volta deve ser > 0");
            if (lapTimeMs <= 0) throw new IllegalStateException("Tempo da volta deve ser > 0");
            return new LapEvent(this);
        }
    }
}
