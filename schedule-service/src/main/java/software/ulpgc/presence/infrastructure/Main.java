package software.ulpgc.presence.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.architecture.operations.CreateScheduleOperation;
import software.ulpgc.presence.architecture.operations.HealthOperation;
import software.ulpgc.presence.architecture.operations.ListSchedulesOperation;
import software.ulpgc.presence.architecture.operations.RetrieveScheduleOperation;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleSerializer;
import software.ulpgc.presence.architecture.ports.ScheduleStore;
import software.ulpgc.presence.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleSerializer;
import software.ulpgc.presence.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlScheduleStore;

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
        ScheduleStore schedules = new MySqlScheduleStore(database).createTableIfMissing();
        ScheduleSerializer scheduleSerializer = new JsonScheduleSerializer();

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/schedules", context -> execute(context, new CreateScheduleOperation(
                new JsonScheduleRequestDeserializer(), new JsonScheduleDeserializer(), schedules, new UuidIdGenerator(), scheduleSerializer)));
        config.routes.get("/schedules", context -> execute(context, new ListSchedulesOperation(schedules, scheduleSerializer)));
        config.routes.get("/schedules/{id}", context -> execute(context, new RetrieveScheduleOperation(schedules, scheduleSerializer)));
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
