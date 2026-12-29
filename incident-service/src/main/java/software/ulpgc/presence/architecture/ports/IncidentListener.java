package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Incident;

public interface IncidentListener {
    void onChange(Incident incident);
}
