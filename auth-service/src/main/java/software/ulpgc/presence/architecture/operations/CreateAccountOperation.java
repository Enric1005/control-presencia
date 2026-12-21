package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.AccountRequest;
import software.ulpgc.presence.architecture.ports.AccountRequestDeserializer;
import software.ulpgc.presence.architecture.ports.AccountSerializer;
import software.ulpgc.presence.architecture.ports.AccountStore;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PasswordHasher;

import java.util.Optional;

public class CreateAccountOperation implements Operation {
    public static final String missingReason = "Escribe el correo y la contraseña inicial";
    public static final String emailReason = "El correo electrónico no es válido";
    public static final String passwordReason = "La contraseña debe tener al menos 8 caracteres";
    public static final String emailTakenReason = "Ya hay una cuenta con ese correo electrónico";
    private final AccountRequestDeserializer deserializer;
    private final AccountStore accounts;
    private final PasswordHasher hasher;
    private final IdGenerator idGenerator;
    private final AccountSerializer serializer;

    public CreateAccountOperation(AccountRequestDeserializer deserializer, AccountStore accounts, PasswordHasher hasher,
                                  IdGenerator idGenerator, AccountSerializer serializer) {
        this.deserializer = deserializer;
        this.accounts = accounts;
        this.hasher = hasher;
        this.idGenerator = idGenerator;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<AccountRequest> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        if (!request.get().hasValidEmail()) return Output.badRequest(emailReason);
        if (!request.get().hasValidPassword()) return Output.badRequest(passwordReason);
        return create(accountFor(request.get()));
    }

    private Output create(Account account) {
        if (!accounts.add(account)) return Output.conflict(emailTakenReason);
        return Output.created(serializer.serialize(account));
    }

    private Account accountFor(AccountRequest request) {
        return new Account(idGenerator.generate(), request.email(), hasher.hash(request.password()), request.employeeId(),
                request.role(), true);
    }
}
