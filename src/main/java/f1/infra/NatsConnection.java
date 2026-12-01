package f1.infra;

import io.nats.client.Connection;
import io.nats.client.Nats;

import java.io.IOException;



public final class NatsConnection {
    private static volatile NatsConnection instance;
    private final Connection connection;

    private NatsConnection() {
        String url = System.getenv().getOrDefault("NATS_URL", "nats://localhost:4222");
        try {
            this.connection = Nats.connect(url);
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException("Não foi possível conectar ao NATS em " + url, e);
        }
    }
    //Singleton
    public static NatsConnection getInstance() {
        if (instance == null) {
            synchronized (NatsConnection.class) {
                if (instance == null) {
                    instance = new NatsConnection();
                }
            }
        }
        return instance;
    }

    public Connection get() { return connection; }

    public void close() {
        try {
            connection.close();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
