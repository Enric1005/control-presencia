package software.ulpgc.presence.architecture.operations.support;

import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.ports.PunchListener;

import java.util.List;

public class PunchEvents {
    private static final System.Logger logger = System.getLogger(PunchEvents.class.getName());
    private final List<PunchListener> listeners;

    public PunchEvents(List<PunchListener> listeners) {
        this.listeners = List.copyOf(listeners);
    }

    public void publish(Punch punch){
        for (PunchListener listener : listeners) {
            notifySafely(listener, punch);
        }
    }

    private void notifySafely(PunchListener listener, Punch punch) {
        try{
            listener.onPunch(punch);
        } catch (RuntimeException exception) {
            logger.log(System.Logger.Level.ERROR, "Punch listener failed", exception);
        }
    }
}
