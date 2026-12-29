package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentFilter;
import software.ulpgc.presence.architecture.ports.IncidentStore;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryIncidentStore implements IncidentStore {
    private final List<Incident> incidents = new ArrayList<>();

    @Override
    public boolean add(Incident incident) {
        return incidents.add(incident);
    }

    @Override
    public boolean update(Incident incident) {
        Incident saved = find(incident.id()).orElseThrow();
        if (saved.changes().size() + 1 != incident.changes().size()) return false;
        incidents.set(incidents.indexOf(saved), incident);
        return true;
    }

    @Override
    public Optional<Incident> find(String id) {
        return incidents.stream().filter(incident -> incident.id().equals(id)).findFirst();
    }

    @Override
    public List<Incident> findOn(String employeeId, LocalDate workdayDate) {
        return incidents.stream()
                .filter(incident -> incident.employeeId().equals(employeeId) && incident.workdayDate().equals(workdayDate))
                .toList();
    }

    @Override
    public List<Incident> findAll(IncidentFilter filter) {
        return incidents.stream().filter(incident -> accepts(filter, incident)).toList();
    }

    private boolean accepts(IncidentFilter filter, Incident incident) {
        return filter.employeeId().filter(employee -> !employee.equals(incident.employeeId())).isEmpty()
                && filter.status().filter(status -> status != incident.status()).isEmpty()
                && filter.type().filter(type -> type != incident.type()).isEmpty()
                && filter.from().filter(incident.workdayDate()::isBefore).isEmpty()
                && filter.to().filter(incident.workdayDate()::isAfter).isEmpty();
    }
}
