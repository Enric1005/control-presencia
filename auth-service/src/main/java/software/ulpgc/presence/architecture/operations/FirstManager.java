package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.ports.AccountStore;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.PasswordHasher;

import java.util.Optional;

public class FirstManager {
    private static final String email = "responsable@example.com";
    private final AccountStore accounts;
    private final PasswordHasher hasher;
    private final IdGenerator idGenerator;

    public FirstManager(AccountStore accounts, PasswordHasher hasher, IdGenerator idGenerator) {
        this.accounts = accounts;
        this.hasher = hasher;
        this.idGenerator = idGenerator;
    }

    public void createIfMissing(String password) {
        if (accounts.hasManager()) return;
        accounts.add(new Account(idGenerator.generate(), email, hasher.hash(password), Optional.empty(), Role.MANAGER, true));
    }
}
