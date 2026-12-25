package software.ulpgc.presence.architecture.model;

public record TeamRequest(String name) {
    private static final int maxNameLength = 100;

    public boolean hasValidName() {
        return name.length() <= maxNameLength && !name.isBlank();
    }
}
