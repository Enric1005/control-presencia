package software.ulpgc.presence.architecture.domain;

import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.model.WorkdaySlot;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public record SlotAttendance(WorkdaySlot slot, List<Punch> punches, Instant now) {
    public SlotAttendance{
        punches = List.copyOf(punches);
    }

    public Optional<Punch> firstEntry(){
        return punches.stream()
                .filter(punch -> punch.type() == PunchType.IN)
                .min(Comparator.comparing(Punch::at));
    }

    public Optional<Punch> lastExit(){
        if (punches.isEmpty()) return Optional.empty();
        return Optional.of(punches.getLast()).filter(punch -> punch.type() == PunchType.OUT);
    }

    public boolean hasEnded(){
        return !now.isBefore(slot.endsAt());
    }

    public long earlyEntryMinutes(){
        if (firstEntry().isEmpty()) return 0;
        return Math.max(0, Duration.between(firstEntry().get().at(), slot.startsAt()).toMinutes());
    }

    public Duration workedUntil(Instant limit) {
        Duration worked = Duration.ZERO;
        for (int index = 1; index < punches.size(); index++) {
            worked = worked.plus(timeBetween(punches.get(index - 1), punches.get(index), limit));
        }
        return worked;
    }

    private Duration timeBetween(Punch entry, Punch exit, Instant limit) {
        if (entry.type() != PunchType.IN || exit.type() != PunchType.OUT) return Duration.ZERO;
        Instant from = latest(entry.at(), slot.startsAt());
        Instant to = earliest(exit.at(), limit);
        return from.isBefore(to) ? Duration.between(from, to) : Duration.ZERO;
    }

    private Instant latest(Instant first, Instant second) {
        return first.isAfter(second) ? first : second;
    }

    private Instant earliest(Instant first, Instant second) {
        return first.isBefore(second) ? first : second;
    }
}
