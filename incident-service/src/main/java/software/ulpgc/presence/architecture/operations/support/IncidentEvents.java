package software.ulpgc.presence.architecture.operations.support;

import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.ports.IncidentListener;

import java.util.List;

public class IncidentEvents {
    private static final System.Logger logger = System.getLogger(IncidentEvents.class.getName());
    private final List<IncidentListener> listeners;

    public IncidentEvents(List<IncidentListener> listeners) {
        this.listeners = List.copyOf(listeners);
    }

    public void publish(Incident incident) {
        for (IncidentListener listener : listeners) {
            notifySafely(listener, incident);
        }
    }

    private void notifySafely(IncidentListener listener, Incident incident) {
        try {
            listener.onChange(incident);
        } catch (RuntimeException exception) {
            logger.log(System.Logger.Level.ERROR, "Incident listener failed", exception);
        }
    }
}
