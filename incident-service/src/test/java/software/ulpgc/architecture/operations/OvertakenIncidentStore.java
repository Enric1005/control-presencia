package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentFilter;
import software.ulpgc.presence.architecture.ports.IncidentStore;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class OvertakenIncidentStore implements IncidentStore {
    private final Incident incident;

    public OvertakenIncidentStore(Incident incident) {
        this.incident = incident;
    }

    @Override
    public boolean add(Incident incident) {
        return false;
    }

    @Override
    public boolean update(Incident incident) {
        return false;
    }

    @Override
    public Optional<Incident> find(String id) {
        return Optional.of(incident);
    }

    @Override
    public List<Incident> findOn(String employeeId, LocalDate workdayDate) {
        return List.of(incident);
    }

    @Override
    public List<Incident> findAll(IncidentFilter filter) {
        return List.of(incident);
    }
}
