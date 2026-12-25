package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AssignmentStore {
    void add(SavedAssignment assignment);
    void end(String id, LocalDate to);
    Optional<SavedAssignment> find(String id);
    List<SavedAssignment> findAll();
    List<SavedAssignment> findOf(Optional<String> employeeId, Optional<String> teamId);
}
