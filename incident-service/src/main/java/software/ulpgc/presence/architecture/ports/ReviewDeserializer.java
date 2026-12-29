package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.ReviewRequest;

import java.util.Optional;

public interface ReviewDeserializer {
    Optional<ReviewRequest> deserialize(String body);
}
