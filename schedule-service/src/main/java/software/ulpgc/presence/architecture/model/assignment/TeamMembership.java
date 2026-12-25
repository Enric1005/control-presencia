package software.ulpgc.presence.architecture.model.assignment;

import java.time.LocalDate;
import java.util.Optional;

public record TeamMembership(String teamId, LocalDate from, Optional<LocalDate> to) {

    public boolean isActiveOn(LocalDate date){
        return !date.isBefore(from) && (to.isEmpty() || !date.isAfter(to.get()));
    }
}
