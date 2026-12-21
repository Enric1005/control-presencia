package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.model.Credentials;
import software.ulpgc.presence.architecture.model.Session;
import software.ulpgc.presence.architecture.ports.AccountStore;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.CredentialsDeserializer;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PasswordHasher;
import software.ulpgc.presence.architecture.ports.SessionSerializer;
import software.ulpgc.presence.architecture.ports.SessionStore;
import software.ulpgc.presence.architecture.ports.TokenGenerator;

import java.time.Instant;
import java.util.Optional;

public class LoginOperation implements Operation {
    public static final String missingReason = "Escribe tu correo y tu contraseña";
    public static final String wrongReason = "El correo o la contraseña no son correctos";
    private final CredentialsDeserializer deserializer;
    private final AccountStore accounts;
    private final PasswordHasher hasher;
    private final TokenGenerator tokenGenerator;
    private final Clock clock;
    private final SessionStore sessions;
    private final SessionSerializer serializer;

    public LoginOperation(CredentialsDeserializer deserializer, AccountStore accounts, PasswordHasher hasher,
                          TokenGenerator tokenGenerator, Clock clock, SessionStore sessions, SessionSerializer serializer) {
        this.deserializer = deserializer;
        this.accounts = accounts;
        this.hasher = hasher;
        this.tokenGenerator = tokenGenerator;
        this.clock = clock;
        this.sessions = sessions;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<Credentials> credentials = deserializer.deserialize(input.body());
        if (credentials.isEmpty()) return Output.badRequest(missingReason);
        Optional<Account> account = accountWith(credentials.get());
        if (account.isEmpty()) return Output.unauthorized(wrongReason);
        return Output.created(serializer.serialize(startSession(account.get()), account.get()));
    }

    private Optional<Account> accountWith(Credentials credentials) {
        return accounts.findByEmail(credentials.email())
                .filter(Account::active)
                .filter(account -> hasher.matches(credentials.password(), account.passwordHash()));
    }

    private Session startSession(Account account) {
        Instant now = clock.now();
        Session session = Session.startingAt(now, tokenGenerator.generate(), account.id());
        sessions.removeExpiredAt(now);
        sessions.add(session);
        return session;
    }
}
