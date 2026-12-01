package f1.observer;

import f1.domain.LapEvent;

//Observer
public interface LapObserver {
    void onLap(LapEvent event);

    default void onRaceFinished() { }
}
