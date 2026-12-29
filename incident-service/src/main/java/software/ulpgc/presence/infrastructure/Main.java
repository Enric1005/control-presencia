package software.ulpgc.presence.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.architecture.operations.HealthOperation;
import software.ulpgc.presence.architecture.operations.JustifyIncidentOperation;
import software.ulpgc.presence.architecture.operations.ListIncidentsOperation;
import software.ulpgc.presence.architecture.operations.RetrieveIncidentOperation;
import software.ulpgc.presence.architecture.operations.ReviewIncidentOperation;
import software.ulpgc.presence.architecture.operations.SyncDetectedIncidentsOperation;
import software.ulpgc.presence.architecture.operations.support.IncidentEvents;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.IncidentSerializer;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.infrastructure.adapters.DatalakeIncidentListener;
import software.ulpgc.presence.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.presence.infrastructure.adapters.JsonDetectedIncidentsDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonIncidentSerializer;
import software.ulpgc.presence.infrastructure.adapters.JsonJustificationDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonReviewDeserializer;
import software.ulpgc.presence.infrastructure.adapters.SystemClock;
import software.ulpgc.presence.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlIncidentStore;

import java.util.List;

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
        IncidentStore incidents = new MySqlIncidentStore(database).createTablesIfMissing();
        IncidentSerializer serializer = new JsonIncidentSerializer();
        Clock clock = new SystemClock();
        IncidentEvents events = new IncidentEvents(List.of(new DatalakeIncidentListener(settings.datalakePath())));

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.get("/incidents", context -> execute(context, new ListIncidentsOperation(incidents, serializer)));
        config.routes.get("/incidents/{id}", context -> execute(context, new RetrieveIncidentOperation(incidents, serializer)));
        config.routes.post("/incidents/{id}/justification", context -> execute(context, new JustifyIncidentOperation(
                new JsonJustificationDeserializer(), incidents, clock, serializer, events)));
        config.routes.post("/incidents/{id}/review", context -> execute(context, new ReviewIncidentOperation(
                new JsonReviewDeserializer(), incidents, clock, serializer, events)));
        config.routes.put("/detected-incidents", context -> execute(context, new SyncDetectedIncidentsOperation(
                new JsonDetectedIncidentsDeserializer(), incidents, clock, new UuidIdGenerator(), events)));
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
