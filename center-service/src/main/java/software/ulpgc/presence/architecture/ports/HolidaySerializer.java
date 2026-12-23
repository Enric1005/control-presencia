package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Holiday;

import java.util.List;

public interface HolidaySerializer {
    String serialize(Holiday holiday);
    String serialize(List<Holiday> holidays);
}
