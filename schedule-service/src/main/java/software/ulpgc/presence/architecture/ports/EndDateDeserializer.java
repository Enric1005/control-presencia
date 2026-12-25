package software.ulpgc.presence.architecture.ports;

import java.time.LocalDate;
import java.util.Optional;

public interface EndDateDeserializer {
    Optional<LocalDate> deserialize(String body);
}
