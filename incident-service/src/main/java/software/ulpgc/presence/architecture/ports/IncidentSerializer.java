package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Incident;

import java.util.List;

public interface IncidentSerializer {
    String serialize(Incident incident);
    String serialize(List<Incident> incidents);
}
