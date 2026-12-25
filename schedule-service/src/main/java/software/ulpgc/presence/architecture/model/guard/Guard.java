package software.ulpgc.presence.architecture.model.guard;

import software.ulpgc.presence.architecture.model.workday.ExpectedSlot;

import java.time.Duration;
import java.time.Instant;

public record Guard(String employeeId, Instant startsAt, Instant endsAt) {
    public static final String endBeforeStartReason = "La guardia tiene que acabar después de empezar";
    public static final String tooLongReason = "Una guardia no puede durar más de 24 horas";
    public static final Duration maxDuration = Duration.ofHours(24);

    public Guard {
        if (!endsAt.isAfter(startsAt)) throw new IllegalArgumentException(endBeforeStartReason);
        if (Duration.between(startsAt, endsAt).compareTo(maxDuration) > 0) throw new IllegalArgumentException(tooLongReason);
    }

    public ExpectedSlot slot(){
        return new ExpectedSlot(startsAt, endsAt);
    }

    public boolean overlaps(Guard other){
        return slot().overlaps(other.slot());
    }
}
