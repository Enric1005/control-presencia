package software.ulpgc.presence.architecture.model.exception;

import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.LocalDate;
import java.util.List;

public record ExceptionRequest(String employeeId, LocalDate from, LocalDate to, String reason, List<TimeSlot> slots) {
    private static final int maxReasonLength = 200;

    public boolean hasValidReason() {
        return !reason.isBlank() && reason.length() <= maxReasonLength;
    }

    public boolean hasValidDates() {
        return !to.isBefore(from);
    }

    public boolean hasValidSlots() {
        return TimeSlot.areInOrderWithoutOverlapping(slots);
    }

    public ScheduleException toException() {
        return new ScheduleException(employeeId, from, to, reason, slots);
    }
}
