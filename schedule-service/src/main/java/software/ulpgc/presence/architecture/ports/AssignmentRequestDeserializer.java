package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.assignment.AssignmentRequest;

import java.util.Optional;

public interface AssignmentRequestDeserializer {
    Optional<AssignmentRequest> deserialize(String body);
}
