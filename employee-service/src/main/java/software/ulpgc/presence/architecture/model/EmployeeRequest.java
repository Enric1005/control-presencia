package software.ulpgc.presence.architecture.model;

public record EmployeeRequest(String name, String centerId, String email, String password) {
    private static final int maxNameLength = 100;

    public boolean hasValidName() {
        return name.length() <= maxNameLength && !name.isBlank();
    }
}
