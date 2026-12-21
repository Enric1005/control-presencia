package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.operations.FirstManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class FirstManagerTest {
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();

    @Test
    void createsTheManagerWithItsPasswordHashed() {
        firstManagerWithId("account-1").createIfMissing("12345678");

        assertThat(accounts.find("account-1")).contains(
                new Account("account-1", "responsable@example.com", "hash of 12345678", Optional.empty(), Role.MANAGER, true));
    }

    @Test
    void doesNotCreateASecondManager() {
        accounts.add(new Account("account-0", "eva@example.com", "hash", Optional.empty(), Role.MANAGER, true));

        firstManagerWithId("account-1").createIfMissing("12345678");

        assertThat(accounts.find("account-1")).isEmpty();
    }

    @Test
    void createsTheManagerEvenIfThereAreEmployees() {
        accounts.add(new Account("account-0", "ana@example.com", "hash", Optional.empty(), Role.EMPLOYEE, true));

        firstManagerWithId("account-1").createIfMissing("12345678");

        assertThat(accounts.hasManager()).isTrue();
    }

    private FirstManager firstManagerWithId(String id) {
        return new FirstManager(accounts, new FakePasswordHasher(), () -> id);
    }
}
