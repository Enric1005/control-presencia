package software.ulpgc.presence.architecture.model.schedule;

public record ScheduleRequest(String name, String data) {
    private static final int maxNameLength = 100;

    public boolean hasValidName() {
        return name.length() <= maxNameLength && !name.isBlank();
    }
}
