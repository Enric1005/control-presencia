package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Credentials;

import java.util.Optional;

public interface CredentialsDeserializer {
    Optional<Credentials> deserialize(String body);
}
