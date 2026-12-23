package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Holiday;
import software.ulpgc.presence.architecture.ports.HolidayStore;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class InMemoryHolidayStore implements HolidayStore {
    private final Map<String, Map<LocalDate, Holiday>> holidays = new HashMap<>();

    @Override
    public boolean add(String centerId, Holiday holiday) {
        return holidaysOf(centerId).putIfAbsent(holiday.date(), holiday) == null;
    }

    @Override
    public List<Holiday> findByYear(String centerId, int year) {
        return holidaysOf(centerId).values().stream().filter(holiday -> holiday.date().getYear() == year).toList();
    }

    @Override
    public void remove(String centerId, LocalDate date) {
        holidaysOf(centerId).remove(date);
    }

    private Map<LocalDate, Holiday> holidaysOf(String centerId) {
        return holidays.computeIfAbsent(centerId, id -> new TreeMap<>());
    }
}
