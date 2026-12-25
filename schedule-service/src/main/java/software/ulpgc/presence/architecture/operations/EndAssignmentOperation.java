package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.architecture.ports.EndDateDeserializer;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.util.Optional;

public class EndAssignmentOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede terminar una asignación";
    public static final String notFoundReason = "Esa asignación no existe";
    public static final String dateReason = "Escribe el último día de la asignación";
    public static final String periodReason = "Esa fecha está fuera del periodo de su horario";
    private final EndDateDeserializer deserializer;
    private final AssignmentStore assignments;

    public EndAssignmentOperation(EndDateDeserializer deserializer, AssignmentStore assignments) {
        this.deserializer = deserializer;
        this.assignments = assignments;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<SavedAssignment> saved = assignments.find(input.pathParam("id"));
        if (saved.isEmpty()) return Output.notFound(notFoundReason);
        Optional<LocalDate> lastDay = deserializer.deserialize(input.body());
        if (lastDay.isEmpty()) return Output.badRequest(dateReason);
        if (!saved.get().assignment().isActiveOn(lastDay.get())) return Output.badRequest(periodReason);
        assignments.end(saved.get().id(), lastDay.get());
        return Output.noContent();
    }
}
