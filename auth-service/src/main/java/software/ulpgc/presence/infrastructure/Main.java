package software.ulpgc.presence.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.architecture.operations.ChangePasswordOperation;
import software.ulpgc.presence.architecture.operations.CloseAccountOperation;
import software.ulpgc.presence.architecture.operations.CreateAccountOperation;
import software.ulpgc.presence.architecture.operations.FirstManager;
import software.ulpgc.presence.architecture.operations.HealthOperation;
import software.ulpgc.presence.architecture.operations.LoginOperation;
import software.ulpgc.presence.architecture.operations.LogoutOperation;
import software.ulpgc.presence.architecture.operations.VerifySessionOperation;
import software.ulpgc.presence.architecture.ports.AccountStore;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PasswordHasher;
import software.ulpgc.presence.architecture.ports.SessionStore;
import software.ulpgc.presence.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.presence.infrastructure.adapters.JsonAccountRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonAccountSerializer;
import software.ulpgc.presence.infrastructure.adapters.JsonCredentialsDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonPasswordChangeDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonSessionSerializer;
import software.ulpgc.presence.infrastructure.adapters.Pbkdf2PasswordHasher;
import software.ulpgc.presence.infrastructure.adapters.SecureRandomTokenGenerator;
import software.ulpgc.presence.infrastructure.adapters.SystemClock;
import software.ulpgc.presence.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlAccountStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlSessionStore;

public class Main {
    private static final System.Logger logger = System.getLogger(Main.class.getName());
    private static final String jsonContentType = "application/json";
    private static final String textContentType = "text/plain; charset=utf-8";
    private static final String unavailableReason = "No se ha podido completar. Inténtalo de nuevo en unos minutos";

    static void main() {
        Settings settings = Settings.from(System.getenv());
        Javalin.create(config -> init(config, settings)).start(settings.port());
    }

    private static void init(JavalinConfig config, Settings settings) {
        MySqlDatabase database = new MySqlDatabase(settings.mysqlUrl(), settings.mysqlUser(), settings.mysqlPassword());
        AccountStore accounts = new MySqlAccountStore(database).createTableIfMissing();
        SessionStore sessions = new MySqlSessionStore(database).createTableIfMissing();
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        IdGenerator idGenerator = new UuidIdGenerator();
        Clock clock = new SystemClock();
        new FirstManager(accounts, hasher, idGenerator).createIfMissing(settings.initialManagerPassword());

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/accounts", context -> execute(context, new CreateAccountOperation(
                new JsonAccountRequestDeserializer(), accounts, hasher, idGenerator, new JsonAccountSerializer())));
        config.routes.post("/sessions", context -> execute(context, new LoginOperation(
                new JsonCredentialsDeserializer(), accounts, hasher, new SecureRandomTokenGenerator(), clock, sessions, new JsonSessionSerializer())));
        config.routes.delete("/sessions/{token}", context -> execute(context, new LogoutOperation(sessions)));
        config.routes.get("/verify", context -> execute(context, new VerifySessionOperation(sessions, accounts, clock)));
        config.routes.post("/accounts/{id}/closing", context -> execute(context, new CloseAccountOperation(accounts)));
        config.routes.put("/accounts/me/password", context -> execute(context, new ChangePasswordOperation(
                new JsonPasswordChangeDeserializer(), accounts, hasher)));
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = outputOf(context, operation);
        context.status(output.status());
        output.headers().forEach(context::header);
        context.contentType(output.isSuccessful() ? jsonContentType : textContentType);
        context.result(output.body());
    }

    private static Operation.Output outputOf(Context context, Operation operation) {
        try {
            return operation.execute(new JavalinContextInput(context));
        } catch (IllegalStateException exception) {
            logger.log(System.Logger.Level.ERROR, "Operation failed", exception);
            return Operation.Output.unavailable(unavailableReason);
        }
    }
}
