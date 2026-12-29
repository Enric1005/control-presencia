package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.CorrectionRequest;

import java.util.Optional;

public interface CorrectionDeserializer {
    Optional<CorrectionRequest> deserialize(String body);
}
