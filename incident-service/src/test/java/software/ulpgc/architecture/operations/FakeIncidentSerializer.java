package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.ports.IncidentSerializer;

import java.util.List;
import java.util.stream.Collectors;

public class FakeIncidentSerializer implements IncidentSerializer {

    @Override
    public String serialize(Incident incident) {
        return incident.id() + ":" + incident.status();
    }

    @Override
    public String serialize(List<Incident> incidents) {
        return incidents.stream().map(Incident::id).collect(Collectors.joining(","));
    }
}
