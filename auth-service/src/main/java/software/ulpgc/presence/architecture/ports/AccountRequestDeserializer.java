package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.AccountRequest;

import java.util.Optional;

public interface AccountRequestDeserializer {
    Optional<AccountRequest> deserialize(String body);
}
