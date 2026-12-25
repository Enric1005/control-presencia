package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;

import java.util.List;

public interface AssignmentSerializer {
    String serialize(SavedAssignment assignment);
    String serialize(List<SavedAssignment> assignments);
}
