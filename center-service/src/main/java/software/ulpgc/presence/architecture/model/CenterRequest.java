package software.ulpgc.presence.architecture.model;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;

public record CenterRequest(String name, ZoneId timeZone, Optional<LocalTime> closingTime) {
    private static final int maxNameLength = 100;

    public boolean hasValidName() {
        return name.length() <= maxNameLength && !name.isBlank();
    }
}
