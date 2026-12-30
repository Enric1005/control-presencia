package software.ulpgc.presence.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public record DayResult(LocalDate date, Duration expected, Duration counted, long earlyEntryMinutes,
                        List<DetectedIncident> incidents) {

    public DayResult {
        incidents = List.copyOf(incidents);
    }

    public Duration deviation() {
        return counted.minus(expected);
    }
}
