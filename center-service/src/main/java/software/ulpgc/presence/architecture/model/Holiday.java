package software.ulpgc.presence.architecture.model;

import java.time.LocalDate;

public record Holiday(LocalDate date, String name) {
    private static final int maxNameLength = 100;

    public boolean hasValidName() {
        return name.length() <= maxNameLength && !name.isBlank();
    }
}
