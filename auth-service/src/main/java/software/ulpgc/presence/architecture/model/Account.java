package software.ulpgc.presence.architecture.model;

import java.util.Optional;

public record Account(String id, String email, String passwordHash, Optional<String> employeeId, Role role, boolean active) {
}
