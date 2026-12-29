package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentFilter;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IncidentStore {
    boolean add(Incident incident);
    boolean update(Incident incident);
    Optional<Incident> find(String id);
    List<Incident> findOn(String employeeId, LocalDate workdayDate);
    List<Incident> findAll(IncidentFilter filter);
}
