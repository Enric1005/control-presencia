package software.ulpgc.presence.architecture.model.schedule;

import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.util.List;
import java.util.Optional;

public record ShiftDay(Optional<TimeSlot> slot) {

    public static ShiftDay working(TimeSlot slot){
        return new ShiftDay(Optional.of(slot));
    }

    public static ShiftDay free(){
        return new ShiftDay(Optional.empty());
    }

    public List<TimeSlot> slots(){
        if (slot().isEmpty()) return List.of();
        return List.of(slot.get());
    }


}
