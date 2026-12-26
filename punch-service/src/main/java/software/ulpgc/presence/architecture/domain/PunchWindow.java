package software.ulpgc.presence.architecture.domain;

import software.ulpgc.presence.architecture.model.WorkdaySlot;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public record PunchWindow(List<WorkdaySlot> slots) {

    public PunchWindow {
        slots = List.copyOf(slots);
    }

    private boolean admitsEntry(WorkdaySlot slot, Instant now){
        Instant opensAt = slot.startsAt().minus(Duration.ofMinutes(60));
        return !now.isBefore(opensAt) && now.isBefore(slot.endsAt());
    }

    private Duration distanceToStart(WorkdaySlot slot, Instant now){
        return Duration.between(slot.startsAt(), now).abs();
    }

    public Optional<WorkdaySlot> slotAt(Instant now){
        return slots.stream()
                .filter(slot -> admitsEntry(slot, now))
                .min(Comparator.comparing(slot -> distanceToStart(slot, now)));
    }
}
