package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.ports.AccountStore;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryAccountStore implements AccountStore {
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    @Override
    public Optional<Account> find(String id) {
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public Optional<Account> findByEmail(String email) {
        return accounts.values().stream().filter(account -> account.email().equalsIgnoreCase(email)).findFirst();
    }

    @Override
    public boolean add(Account account) {
        if (findByEmail(account.email()).isPresent()) return false;
        accounts.put(account.id(), account);
        return true;
    }

    @Override
    public boolean hasManager() {
        return accounts.values().stream().anyMatch(account -> account.role() == Role.MANAGER);
    }
}
