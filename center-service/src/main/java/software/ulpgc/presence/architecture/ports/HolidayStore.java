package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Holiday;

import java.time.LocalDate;
import java.util.List;

public interface HolidayStore {
    boolean add(String centerId, Holiday holiday);
    List<Holiday> findByYear(String centerId, int year);
    void remove(String centerId, LocalDate date);
}
