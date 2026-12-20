package software.ulpgc.presence.architecture.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

public record TimeSlot(LocalTime start, LocalTime end) {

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
}
