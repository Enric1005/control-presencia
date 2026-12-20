package software.ulpgc.presence.architecture.model;

import java.time.LocalDate;
import java.util.List;

public interface Schedule {
    List<TimeSlot> slotsOn(LocalDate date, LocalDate assignedFrom);
    boolean worksOnHolidays();
}
