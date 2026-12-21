package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.operations.CloseAccountOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CloseAccountOperationTest {
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();

    @Test
    void closesOnlyTheAccountOfThePath() {
        accounts.add(new Account("account-1", "ana@example.com", "hash", Optional.empty(), Role.EMPLOYEE, true));
        accounts.add(new Account("account-2", "luis@example.com", "hash", Optional.empty(), Role.EMPLOYEE, true));

        Operation.Output output = new CloseAccountOperation(accounts).execute(FakeInput.withPathParam("id", "account-2"));

        assertThat(output).isEqualTo(Operation.Output.noContent());
        assertThat(accounts.find("account-1").orElseThrow().active()).isTrue();
        assertThat(accounts.find("account-2").orElseThrow().active()).isFalse();
    }
}
