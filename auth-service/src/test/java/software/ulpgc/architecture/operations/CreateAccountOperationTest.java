package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.AccountRequest;
import software.ulpgc.presence.architecture.operations.CreateAccountOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CreateAccountOperationTest {
    private static final AccountRequest request = new AccountRequest("ana@example.com", "12345678", Optional.of("employee-1"));
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();

    @Test
    void createsTheAccountWithItsPasswordHashed() {
        Operation.Output output = create(Optional.of(request));

        assertThat(output).isEqualTo(Operation.Output.created("account-1"));
        assertThat(accounts.find("account-1"))
                .contains(new Account("account-1", "ana@example.com", "hash of 12345678", Optional.of("employee-1")));
    }

    @Test
    void anUnreadableRequestIsABadRequest() {
        assertThat(create(Optional.empty())).isEqualTo(Operation.Output.badRequest(CreateAccountOperation.missingReason));
    }

    @Test
    void anInvalidEmailIsABadRequest() {
        Operation.Output output = create(Optional.of(new AccountRequest("ana", "12345678", Optional.empty())));

        assertThat(output).isEqualTo(Operation.Output.badRequest(CreateAccountOperation.emailReason));
        assertThat(accounts.find("account-1")).isEmpty();
    }

    @Test
    void aShortPasswordIsABadRequest() {
        Operation.Output output = create(Optional.of(new AccountRequest("ana@example.com", "1234567", Optional.empty())));

        assertThat(output).isEqualTo(Operation.Output.badRequest(CreateAccountOperation.passwordReason));
        assertThat(accounts.find("account-1")).isEmpty();
    }

    @Test
    void anEmailInUseIsAConflictAndKeepsTheFirstAccount() {
        Account first = new Account("account-0", "ANA@example.com", "hash", Optional.empty());
        accounts.add(first);

        assertThat(create(Optional.of(request))).isEqualTo(Operation.Output.conflict(CreateAccountOperation.emailTakenReason));
        assertThat(accounts.findByEmail("ana@example.com")).contains(first);
    }

    private Operation.Output create(Optional<AccountRequest> request) {
        return new CreateAccountOperation(body -> request, accounts, new FakePasswordHasher(), () -> "account-1", Account::id)
                .execute(FakeInput.empty());
    }
}
