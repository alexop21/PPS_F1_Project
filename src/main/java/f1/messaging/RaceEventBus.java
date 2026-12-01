package f1.messaging;

import f1.domain.LapEvent;
import f1.infra.NatsConnection;
import f1.observer.LapObserver;
import io.nats.client.*;
import io.nats.client.api.StorageType;
import io.nats.client.api.StreamConfiguration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

// Facade
public class RaceEventBus implements AutoCloseable {
    private static final String STREAM = "F1";
    private static final String SUBJECT = "f1.lap";
    private static final String DURABLE = "f1-processor";

    private final JetStream js;
    private final JetStreamSubscription subscription;
    private final List<LapObserver> observers = new ArrayList<>();

    public RaceEventBus() {
        try {
            Connection nc = NatsConnection.getInstance().get();
            JetStreamManagement jsm = nc.jetStreamManagement();
            jsm.addStream(StreamConfiguration.builder()
                    .name(STREAM)
                    .subjects("f1.>")
                    .storageType(StorageType.File)
                    .build());
            this.js = nc.jetStream();
            this.subscription = js.subscribe(SUBJECT,
                    PullSubscribeOptions.builder().stream(STREAM).durable(DURABLE).build());
        } catch (IOException | JetStreamApiException e) {
            throw new IllegalStateException("Falha ao configurar o JetStream", e);
        }
    }

    public void subscribe(LapObserver observer) { observers.add(observer); }

    public void publishLap(LapEvent event) {
        try {
            PublishOptions opts = PublishOptions.builder()
                    .messageId(event.getDriver() + "-" + event.getLap() + "-" + System.nanoTime())
                    .build();
            js.publish(SUBJECT, null, event.toPayload().getBytes(StandardCharsets.UTF_8), opts);
        } catch (IOException | JetStreamApiException e) {
            throw new IllegalStateException("Falha ao publicar evento", e);
        }
    }

// read, notify
    public int consumeAll() {
        int count = 0;
        while (true) {
            List<Message> batch = subscription.fetch(10, Duration.ofSeconds(1));
            if (batch.isEmpty()) break;
            for (Message m : batch) {
                LapEvent event = LapEvent.fromPayload(new String(m.getData(), StandardCharsets.UTF_8));
                observers.forEach(o -> o.onLap(event));
                m.ack();
                count++;
            }
        }
        observers.forEach(LapObserver::onRaceFinished);
        return count;
    }

    @Override
    public void close() { NatsConnection.getInstance().close(); }
}
