package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.ports.AssignmentStore;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryAssignmentStore implements AssignmentStore {
    private final List<SavedAssignment> assignments = new ArrayList<>();

    @Override
    public void add(SavedAssignment assignment) {
        assignments.add(assignment);
    }

    @Override
    public void end(String id, LocalDate to) {
        assignments.replaceAll(saved -> saved.id().equals(id) ? ended(saved, to) : saved);
    }

    private SavedAssignment ended(SavedAssignment saved, LocalDate to) {
        Assignment assignment = saved.assignment();
        return new SavedAssignment(saved.id(), new Assignment(assignment.scheduleId(), assignment.employeeId(), assignment.teamId(),
                assignment.from(), Optional.of(to)));
    }

    @Override
    public Optional<SavedAssignment> find(String id) {
        return assignments.stream().filter(saved -> saved.id().equals(id)).findFirst();
    }

    @Override
    public List<SavedAssignment> findAll() {
        return List.copyOf(assignments);
    }

    @Override
    public List<SavedAssignment> findOf(Optional<String> employeeId, Optional<String> teamId) {
        return assignments.stream()
                .filter(saved -> saved.assignment().employeeId().equals(employeeId) && saved.assignment().teamId().equals(teamId))
                .toList();
    }
}
