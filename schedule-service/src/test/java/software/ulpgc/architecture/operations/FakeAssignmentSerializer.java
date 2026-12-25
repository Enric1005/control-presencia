package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.ports.AssignmentSerializer;

import java.util.List;

public class FakeAssignmentSerializer implements AssignmentSerializer {

    @Override
    public String serialize(SavedAssignment assignment) {
        return assignment.id();
    }

    @Override
    public String serialize(List<SavedAssignment> assignments) {
        return String.join(",", assignments.stream().map(SavedAssignment::id).toList());
    }
}
