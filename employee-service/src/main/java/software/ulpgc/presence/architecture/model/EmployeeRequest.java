package software.ulpgc.presence.architecture.model;

public record EmployeeRequest(String code, String name, String centerId, String email, String password) {
    private static final String validCode = "[0-9]{6}";
    private static final int maxNameLength = 100;

    public boolean hasValidCode() {
        return code.matches(validCode);
    }

    public boolean hasValidName() {
        return name.length() <= maxNameLength && !name.isBlank();
    }
}
