package software.ulpgc.presence.architecture.model;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;

public record Center(String id, String name, ZoneId timeZone, Optional<LocalTime> closingTime) {
}
