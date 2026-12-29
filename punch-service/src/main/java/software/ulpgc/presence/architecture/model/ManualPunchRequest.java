package software.ulpgc.presence.architecture.model;

import java.time.Instant;

public record ManualPunchRequest(String employeeId, PunchType type, Instant at, String reason) {
}
