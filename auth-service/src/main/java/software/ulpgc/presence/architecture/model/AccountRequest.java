package software.ulpgc.presence.architecture.model;

import java.util.Optional;

public record AccountRequest(String email, String password, Optional<String> employeeId, Role role) {
    private static final int maxEmailLength = 254;
    private static final int minPasswordLength = 8;
    private static final String emailPattern = "[^\\s@]+@[^\\s@]+\\.[^\\s@]+";

    public boolean hasValidEmail() {
        return email.length() <= maxEmailLength && email.matches(emailPattern);
    }

    public boolean hasValidPassword() {
        return password.length() >= minPasswordLength;
    }
}
