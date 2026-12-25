package software.ulpgc.presence.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record TeamChange(Optional<String> teamId, LocalDate from) {
}
