package software.ulpgc.presence.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record TeamMembership(String id, String employeeId, String teamId, LocalDate from, Optional<LocalDate> to) {

    public TeamMembership endingOn(LocalDate date) {
        return new TeamMembership(id, employeeId, teamId, from, Optional.of(date));
    }

    public boolean reaches(LocalDate date) {
        return to.isEmpty() || !to.get().isBefore(date);
    }
}
