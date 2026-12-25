package software.ulpgc.presence.architecture.domain;

import software.ulpgc.presence.architecture.model.workday.ExpectedSlot;
import software.ulpgc.presence.architecture.model.workday.WorkdaySlot;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record ExitLimits(ZoneId zone, Optional<LocalTime> closingTime) {
    private static final Duration nextSlotMargin = Duration.ofMinutes(10);
    private static final Duration openCenterWait = Duration.ofHours(4);

    public List<WorkdaySlot> limit(List<ExpectedSlot> slots) {
        List<WorkdaySlot> result = new ArrayList<>();
        for (int index = 0; index < slots.size(); index++) {
            result.add(limited(slots.get(index), nextOf(slots, index)));
        }
        return result;
    }

    private Optional<ExpectedSlot> nextOf(List<ExpectedSlot> slots, int index) {
        if (index + 1 >= slots.size()) return Optional.empty();
        return Optional.of(slots.get(index + 1));
    }

    private WorkdaySlot limited(ExpectedSlot slot, Optional<ExpectedSlot> next) {
        Instant exitAt = capped(exitFor(slot), slot, next);
        Instant closeAt = capped(closeFor(slot), slot, next);
        return new WorkdaySlot(slot.startsAt(), slot.endsAt(), exitAt, closeAt);
    }

    private Instant exitFor(ExpectedSlot slot) {
        return closingTime.map(time -> nextClosing(slot.endsAt(), time)).orElse(slot.endsAt());
    }

    private Instant closeFor(ExpectedSlot slot) {
        return closingTime.map(time -> nextClosing(slot.endsAt(), time)).orElse(slot.endsAt().plus(openCenterWait));
    }

    private Instant nextClosing(Instant end, LocalTime time) {
        LocalDate endDay = end.atZone(zone).toLocalDate();
        Instant sameDay = closingOn(endDay, time);
        return sameDay.isBefore(end) ? closingOn(endDay.plusDays(1), time) : sameDay;
    }

    private Instant closingOn(LocalDate day, LocalTime time) {
        return day.atTime(time).atZone(zone).toInstant();
    }

    private Instant capped(Instant value, ExpectedSlot slot, Optional<ExpectedSlot> next) {
        if (next.isEmpty()) return value;
        Instant latest = next.get().startsAt().minus(nextSlotMargin);
        return later(slot.endsAt(), earlier(value, latest));
    }

    private Instant earlier(Instant first, Instant second) {
        return first.isBefore(second) ? first : second;
    }

    private Instant later(Instant first, Instant second) {
        return first.isAfter(second) ? first : second;
    }
}
