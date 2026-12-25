package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.TeamRequest;

import java.util.Optional;

public interface TeamRequestDeserializer {
    Optional<TeamRequest> deserialize(String body);
}
