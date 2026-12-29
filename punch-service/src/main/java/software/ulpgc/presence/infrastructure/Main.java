package software.ulpgc.presence.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.architecture.operations.CloseForgottenEntriesOperation;
import software.ulpgc.presence.architecture.operations.CorrectPunchOperation;
import software.ulpgc.presence.architecture.operations.HealthOperation;
import software.ulpgc.presence.architecture.operations.RecordManualPunchOperation;
import software.ulpgc.presence.architecture.operations.RecordPunchOperation;
import software.ulpgc.presence.architecture.operations.RetrievePunchesOperation;
import software.ulpgc.presence.architecture.operations.support.PunchEvents;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PunchSerializer;
import software.ulpgc.presence.architecture.ports.PunchStore;
import software.ulpgc.presence.architecture.ports.WorkdayCalendar;
import software.ulpgc.presence.infrastructure.adapters.DatalakePunchListener;
import software.ulpgc.presence.infrastructure.adapters.HttpWorkdayCalendar;
import software.ulpgc.presence.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.presence.infrastructure.adapters.JsonCorrectionDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonManualPunchDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonPunchSerializer;
import software.ulpgc.presence.infrastructure.adapters.JsonPunchTypeDeserializer;
import software.ulpgc.presence.infrastructure.adapters.SystemClock;
import software.ulpgc.presence.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlPunchStore;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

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
        PunchStore punches = new MySqlPunchStore(database).createTablesIfMissing();
        WorkdayCalendar calendar = new HttpWorkdayCalendar(settings.scheduleServiceUrl());
        PunchSerializer serializer = new JsonPunchSerializer();
        IdGenerator ids = new UuidIdGenerator();
        Clock clock = new SystemClock();
        PunchEvents events = new PunchEvents(List.of(new DatalakePunchListener(settings.datalakePath())));

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/punches", context -> execute(context, new RecordPunchOperation(
                new JsonPunchTypeDeserializer(), punches, calendar, clock, ids, serializer, events)));
        config.routes.get("/punches", context -> execute(context, new RetrievePunchesOperation(punches, serializer)));
        config.routes.post("/manual-punches", context -> execute(context, new RecordManualPunchOperation(
                new JsonManualPunchDeserializer(), punches, calendar, clock, ids, serializer, events)));
        config.routes.post("/punches/{id}/correction", context -> execute(context, new CorrectPunchOperation(
                new JsonCorrectionDeserializer(), punches, clock, ids, serializer, events)));

        schedule(new CloseForgottenEntriesOperation(punches, clock, ids, events));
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

    private static void closeSafely(CloseForgottenEntriesOperation closing) {
        try {
            closing.execute();
        } catch (RuntimeException exception) {
            logger.log(System.Logger.Level.ERROR, "Closing forgotten entries failed", exception);
        }
    }

    private static void schedule(CloseForgottenEntriesOperation closing) {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleWithFixedDelay(() -> closeSafely(closing), 0, 1, TimeUnit.MINUTES);
    }
}
