package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.TeamChange;

import java.util.Optional;

public interface TeamChangeDeserializer {
    Optional<TeamChange> deserialize(String body);
}
