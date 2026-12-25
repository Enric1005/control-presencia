package software.ulpgc.presence.architecture.model.workday;

import java.time.LocalDate;
import java.util.List;

public record Workday(LocalDate date, List<WorkdaySlot> slots) {

    public Workday {
        slots = List.copyOf(slots);
    }
}
