package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Account;
import software.ulpgc.presence.architecture.ports.AccountStore;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.SessionStore;

import java.util.Map;
import java.util.Optional;

public class VerifySessionOperation implements Operation {
    public static final String signInReason = "Tu sesión ha caducado o no has entrado. Vuelve a entrar";
    public static final String accountHeader = "X-Account-Id";
    public static final String employeeHeader = "X-Employee-Id";
    public static final String roleHeader = "X-Role";
    private static final String bearerPrefix = "Bearer ";
    private final SessionStore sessions;
    private final AccountStore accounts;
    private final Clock clock;

    public VerifySessionOperation(SessionStore sessions, AccountStore accounts, Clock clock) {
        this.sessions = sessions;
        this.accounts = accounts;
        this.clock = clock;
    }

    @Override
    public Output execute(Input input) {
        Optional<Account> account = tokenOf(input).flatMap(this::accountOf);
        if (account.isEmpty()) return Output.unauthorized(signInReason);
        return Output.noContent(identityOf(account.get()));
    }

    private Optional<String> tokenOf(Input input) {
        return input.header("Authorization")
                .filter(authorization -> authorization.startsWith(bearerPrefix))
                .map(authorization -> authorization.substring(bearerPrefix.length()).strip());
    }

    private Optional<Account> accountOf(String token) {
        return sessions.find(token)
                .filter(session -> session.isValidAt(clock.now()))
                .flatMap(session -> accounts.find(session.accountId()))
                .filter(Account::active);
    }

    private Map<String, String> identityOf(Account account) {
        return Map.of(
                accountHeader, account.id(),
                employeeHeader, account.employeeId().orElse(""),
                roleHeader, account.role().name());
    }
}
