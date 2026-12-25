package software.ulpgc.presence.architecture.model.assignment;

import java.time.LocalDate;
import java.util.Optional;

public record AssignmentRequest(String scheduleId, Optional<String> employeeId, Optional<String> teamId, LocalDate from,
                                Optional<LocalDate> to) {

    public boolean isForAnEmployeeOrATeam() {
        return employeeId.isPresent() != teamId.isPresent();
    }

    public boolean hasValidDates() {
        return to.isEmpty() || !to.get().isBefore(from);
    }

    public Assignment toAssignment() {
        return new Assignment(scheduleId, employeeId, teamId, from, to);
    }
}
