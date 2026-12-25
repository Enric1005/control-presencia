package software.ulpgc.presence.architecture.model.workday;

import java.time.Instant;

public record ExpectedSlot(Instant startsAt, Instant endsAt) {

    public boolean overlaps(ExpectedSlot other){
        return other.startsAt.isBefore(endsAt) && startsAt.isBefore(other.endsAt);
    }
}
