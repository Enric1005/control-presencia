package software.ulpgc.presence.architecture.model;

import java.time.LocalDate;

public record AssignedSchedule(Schedule schedule, LocalDate from) {
}
