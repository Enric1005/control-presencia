package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.AssignmentSerializer;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.List;
import java.util.Optional;

public class ListAssignmentsOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede ver las asignaciones";
    private final AssignmentStore assignments;
    private final AssignmentSerializer serializer;

    public ListAssignmentsOperation(AssignmentStore assignments, AssignmentSerializer serializer) {
        this.assignments = assignments;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        return Output.ok(serializer.serialize(assignmentsOf(input.queryParam("employeeId"))));
    }

    private List<SavedAssignment> assignmentsOf(Optional<String> employeeId) {
        if (employeeId.isEmpty()) return assignments.findAll();
        return assignments.findOf(employeeId, Optional.empty());
    }
}
