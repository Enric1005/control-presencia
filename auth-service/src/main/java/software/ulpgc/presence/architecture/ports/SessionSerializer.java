package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Session;

public interface SessionSerializer {
    String serialize(Session session, Account account);
}
