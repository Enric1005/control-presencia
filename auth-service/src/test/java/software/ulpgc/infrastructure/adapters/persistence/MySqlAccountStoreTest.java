package software.ulpgc.infrastructure.adapters.persistence;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.ports.AccountStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlAccountStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "MYSQL_URL", matches = ".+")
class MySqlAccountStoreTest {
    private final MySqlDatabase database = TestDatabase.connect();
    private final String email = UUID.randomUUID() + "@example.com";
    private final Account account = accountWith(email, Optional.of("employee-1"));
    private AccountStore store;

    @BeforeEach
    void createStore() {
        store = new MySqlAccountStore(database).createTableIfMissing();
    }

    @AfterEach
    void removeAccounts() {
        database.update("DELETE FROM accounts WHERE email IN (?, ?)", email, "manager-" + email);
    }

    @Test
    void addsAnAccountAndFindsItByIdAndEmail() {
        assertThat(store.add(account)).isTrue();

        assertThat(store.find(account.id())).contains(account);
        assertThat(store.findByEmail(email)).contains(account);
    }

    @Test
    void keepsAnAccountWithoutEmployee() {
        Account withoutEmployee = accountWith(email, Optional.empty());

        store.add(withoutEmployee);

        assertThat(store.find(withoutEmployee.id())).contains(withoutEmployee);
    }

    @Test
    void knowsWhetherThereIsAManager() {
        store.add(account);
        assertThat(store.hasManager()).isFalse();

        store.add(new Account("manager of " + email, "manager-" + email, "hash", Optional.empty(), Role.MANAGER, true));

        assertThat(store.hasManager()).isTrue();
    }

    @Test
    void keepsAClosedAccount() {
        Account closed = new Account(account.id(), email, "hash", Optional.empty(), Role.EMPLOYEE, false);

        store.add(closed);

        assertThat(store.find(closed.id())).contains(closed);
    }

    @Test
    void closesOnlyTheAccountOfTheIdentifier() {
        Account other = new Account("manager of " + email, "manager-" + email, "hash", Optional.empty(), Role.EMPLOYEE, true);
        store.add(account);
        store.add(other);

        store.close(account.id());

        assertThat(store.find(account.id()).orElseThrow().active()).isFalse();
        assertThat(store.find(other.id())).contains(other);
    }

    @Test
    void changesOnlyThePasswordHash() {
        store.add(account);

        store.changePassword(account.id(), "new hash");

        assertThat(store.find(account.id()))
                .contains(new Account(account.id(), email, "new hash", Optional.of("employee-1"), Role.EMPLOYEE, true));
    }

    @Test
    void anUnknownAccountIsEmpty() {
        assertThat(store.find(account.id())).isEmpty();
        assertThat(store.findByEmail(email)).isEmpty();
    }

    @Test
    void rejectsAnEmailInUseEvenWithOtherCapitalLetters() {
        store.add(account);

        assertThat(store.add(accountWith(email.toUpperCase(), Optional.empty()))).isFalse();
        assertThat(store.findByEmail(email.toUpperCase())).contains(account);
    }

    private static Account accountWith(String email, Optional<String> employeeId) {
        return new Account(UUID.randomUUID().toString(), email, "hash", employeeId, Role.EMPLOYEE, true);
    }
}
