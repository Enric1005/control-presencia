package software.ulpgc.presence.architecture.model.assignment;

import software.ulpgc.presence.architecture.model.schedule.Schedule;

import java.time.LocalDate;

public record AssignedSchedule(Schedule schedule, LocalDate from) {
}
