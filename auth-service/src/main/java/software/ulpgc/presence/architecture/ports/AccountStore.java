package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Account;

import java.util.Optional;

public interface AccountStore {
    Optional<Account> find(String id);

    Optional<Account> findByEmail(String email);

    boolean add(Account account);

    boolean hasManager();

    void close(String id);

    void changePassword(String id, String passwordHash);
}
