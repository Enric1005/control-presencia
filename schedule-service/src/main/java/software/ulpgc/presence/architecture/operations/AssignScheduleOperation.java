package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.AssignmentRequest;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.AssignmentRequestDeserializer;
import software.ulpgc.presence.architecture.ports.AssignmentSerializer;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.util.List;
import java.util.Optional;

public class AssignScheduleOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede asignar horarios";
    public static final String missingReason = "Elige el horario, a quién se asigna y desde qué día";
    public static final String targetReason = "Elige un empleado o un equipo, pero no los dos";
    public static final String scheduleReason = "Ese horario no existe";
    public static final String employeeReason = "Ese empleado no existe";
    public static final String teamReason = "Ese equipo no existe";
    public static final String overlapReason = "Ya tiene un horario asignado en esas fechas";
    private final AssignmentRequestDeserializer deserializer;
    private final ScheduleStore schedules;
    private final EmployeeDirectory employees;
    private final AssignmentStore assignments;
    private final IdGenerator idGenerator;
    private final AssignmentSerializer serializer;

    public AssignScheduleOperation(AssignmentRequestDeserializer deserializer, ScheduleStore schedules, EmployeeDirectory employees,
                                   AssignmentStore assignments, IdGenerator idGenerator, AssignmentSerializer serializer) {
        this.deserializer = deserializer;
        this.schedules = schedules;
        this.employees = employees;
        this.assignments = assignments;
        this.idGenerator = idGenerator;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<AssignmentRequest> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        if (!request.get().isForAnEmployeeOrATeam()) return Output.badRequest(targetReason);
        if (!request.get().hasValidDates()) return Output.badRequest(Assignment.endBeforeStartReason);
        if (schedules.find(request.get().scheduleId()).isEmpty()) return Output.notFound(scheduleReason);
        if (isForAnUnknownEmployee(request.get())) return Output.notFound(employeeReason);
        if (isForAnUnknownTeam(request.get())) return Output.notFound(teamReason);
        return assign(request.get().toAssignment());
    }

    private boolean isForAnUnknownEmployee(AssignmentRequest request) {
        return request.employeeId().isPresent() && employees.find(request.employeeId().get()).isEmpty();
    }

    private boolean isForAnUnknownTeam(AssignmentRequest request) {
        return request.teamId().isPresent() && !employees.hasTeam(request.teamId().get());
    }

    private Output assign(Assignment assignment) {
        if (overlapsAnother(assignment)) return Output.conflict(overlapReason);
        SavedAssignment saved = new SavedAssignment(idGenerator.generate(), assignment);
        assignments.add(saved);
        return Output.created(serializer.serialize(saved));
    }

    private boolean overlapsAnother(Assignment assignment) {
        List<SavedAssignment> others = assignments.findOf(assignment.employeeId(), assignment.teamId());
        return others.stream().anyMatch(other -> other.assignment().overlaps(assignment));
    }
}
