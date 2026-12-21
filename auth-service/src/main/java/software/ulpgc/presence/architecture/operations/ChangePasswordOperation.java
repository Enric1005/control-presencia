package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.PasswordChange;
import software.ulpgc.presence.architecture.ports.AccountStore;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PasswordChangeDeserializer;
import software.ulpgc.presence.architecture.ports.PasswordHasher;

import java.util.Optional;

public class ChangePasswordOperation implements Operation {
    public static final String missingReason = "Escribe tu contraseña actual y la nueva";
    public static final String passwordReason = "La contraseña debe tener al menos 8 caracteres";
    public static final String wrongReason = "La contraseña actual no es correcta";
    private final PasswordChangeDeserializer deserializer;
    private final AccountStore accounts;
    private final PasswordHasher hasher;

    public ChangePasswordOperation(PasswordChangeDeserializer deserializer, AccountStore accounts, PasswordHasher hasher) {
        this.deserializer = deserializer;
        this.accounts = accounts;
        this.hasher = hasher;
    }

    @Override
    public Output execute(Input input) {
        Optional<PasswordChange> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        if (!request.get().hasValidNewPassword()) return Output.badRequest(passwordReason);
        Optional<Account> account = input.header(VerifySessionOperation.accountHeader).flatMap(accounts::find);
        if (account.isEmpty()) return Output.unauthorized(VerifySessionOperation.signInReason);
        return change(account.get(), request.get());
    }

    private Output change(Account account, PasswordChange request) {
        if (!hasher.matches(request.currentPassword(), account.passwordHash())) return Output.badRequest(wrongReason);
        accounts.changePassword(account.id(), hasher.hash(request.newPassword()));
        return Output.noContent();
    }
}
