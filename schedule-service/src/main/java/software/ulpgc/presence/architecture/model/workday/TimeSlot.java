package software.ulpgc.presence.architecture.model.workday;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

public record TimeSlot(LocalTime start, LocalTime end) {
    private static final LocalDate anyDay = LocalDate.of(2000, 1, 1);

    public static boolean areInOrderWithoutOverlapping(List<TimeSlot> slots) {
        for (int index = 1; index < slots.size(); index++) {
            if (slots.get(index).startsBeforeEndOf(slots.get(index - 1))) return false;
        }
        return true;
    }

    public boolean crossesMidnight() {
        return !start.isBefore(end);
    }

    public ExpectedSlot expectedOn(LocalDate date, ZoneId zone) {
        LocalDate endDate = crossesMidnight() ? date.plusDays(1) : date;
        return new ExpectedSlot(
                date.atTime(start).atZone(zone).toInstant(),
                endDate.atTime(end).atZone(zone).toInstant()
        );
    }

    private boolean startsBeforeEndOf(TimeSlot previous) {
        return expectedOn(anyDay, ZoneOffset.UTC).startsAt().isBefore(previous.expectedOn(anyDay, ZoneOffset.UTC).endsAt());
    }
}
