package software.ulpgc.presence.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.architecture.operations.CreateCenterOperation;
import software.ulpgc.presence.architecture.operations.HealthOperation;
import software.ulpgc.presence.architecture.operations.ListCentersOperation;
import software.ulpgc.presence.architecture.operations.RetrieveCenterOperation;
import software.ulpgc.presence.architecture.ports.CenterSerializer;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.presence.infrastructure.adapters.JsonCenterRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonCenterSerializer;
import software.ulpgc.presence.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlCenterStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;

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
        CenterStore centers = new MySqlCenterStore(database).createTableIfMissing();
        CenterSerializer serializer = new JsonCenterSerializer();

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/centers", context -> execute(context, new CreateCenterOperation(
                new JsonCenterRequestDeserializer(), centers, new UuidIdGenerator(), serializer)));
        config.routes.get("/centers", context -> execute(context, new ListCentersOperation(centers, serializer)));
        config.routes.get("/centers/{id}", context -> execute(context, new RetrieveCenterOperation(centers, serializer)));
    }

    private static void execute(Context context, Operation operation) {
        Operation.Output output = outputOf(context, operation);
        context.status(output.status());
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
