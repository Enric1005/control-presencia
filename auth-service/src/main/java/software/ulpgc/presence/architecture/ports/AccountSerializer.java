package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Account;

public interface AccountSerializer {
    String serialize(Account account);
}
