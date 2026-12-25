package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.exception.ExceptionRequest;

import java.util.Optional;

public interface ExceptionRequestDeserializer {
    Optional<ExceptionRequest> deserialize(String body);
}
