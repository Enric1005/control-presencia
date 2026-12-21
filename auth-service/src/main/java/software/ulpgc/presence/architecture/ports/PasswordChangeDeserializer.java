package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.PasswordChange;

import java.util.Optional;

public interface PasswordChangeDeserializer {
    Optional<PasswordChange> deserialize(String body);
}
