package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.PasswordChange;
import software.ulpgc.presence.architecture.model.Role;
import software.ulpgc.presence.architecture.operations.ChangePasswordOperation;
import software.ulpgc.presence.architecture.operations.VerifySessionOperation;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ChangePasswordOperationTest {
    private static final Operation.Input signedIn = FakeInput.withHeader("X-Account-Id", "account-1");
    private final InMemoryAccountStore accounts = new InMemoryAccountStore();

    @BeforeEach
    void addAccount() {
        accounts.add(new Account("account-1", "ana@example.com", "hash of 12345678", Optional.empty(), Role.EMPLOYEE, true));
    }

    @Test
    void keepsTheNewPasswordHashed() {
        assertThat(change(signedIn, new PasswordChange("12345678", "abcdefgh"))).isEqualTo(Operation.Output.noContent());

        assertThat(passwordHash()).isEqualTo("hash of abcdefgh");
    }

    @Test
    void aWrongCurrentPasswordIsABadRequestAndChangesNothing() {
        assertThat(change(signedIn, new PasswordChange("87654321", "abcdefgh")))
                .isEqualTo(Operation.Output.badRequest(ChangePasswordOperation.wrongReason));

        assertThat(passwordHash()).isEqualTo("hash of 12345678");
    }

    @Test
    void aShortNewPasswordIsABadRequestAndChangesNothing() {
        assertThat(change(signedIn, new PasswordChange("12345678", "abcdefg")))
                .isEqualTo(Operation.Output.badRequest(ChangePasswordOperation.passwordReason));

        assertThat(passwordHash()).isEqualTo("hash of 12345678");
    }

    @Test
    void anUnreadableRequestIsABadRequest() {
        assertThat(new ChangePasswordOperation(body -> Optional.empty(), accounts, new FakePasswordHasher()).execute(signedIn))
                .isEqualTo(Operation.Output.badRequest(ChangePasswordOperation.missingReason));
    }

    @Test
    void anUnknownOrMissingAccountIsUnauthorized() {
        Operation.Output unauthorized = Operation.Output.unauthorized(VerifySessionOperation.signInReason);
        PasswordChange request = new PasswordChange("12345678", "abcdefgh");

        assertThat(change(FakeInput.empty(), request)).isEqualTo(unauthorized);
        assertThat(change(FakeInput.withHeader("X-Account-Id", "account-2"), request)).isEqualTo(unauthorized);
    }

    private Operation.Output change(Operation.Input input, PasswordChange request) {
        return new ChangePasswordOperation(body -> Optional.of(request), accounts, new FakePasswordHasher()).execute(input);
    }

    private String passwordHash() {
        return accounts.find("account-1").orElseThrow().passwordHash();
    }
}
