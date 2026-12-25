package software.ulpgc.presence.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.architecture.operations.AssignScheduleOperation;
import software.ulpgc.presence.architecture.operations.CreateScheduleOperation;
import software.ulpgc.presence.architecture.operations.EndAssignmentOperation;
import software.ulpgc.presence.architecture.operations.HealthOperation;
import software.ulpgc.presence.architecture.operations.ListAssignmentsOperation;
import software.ulpgc.presence.architecture.operations.ListSchedulesOperation;
import software.ulpgc.presence.architecture.operations.RetrieveScheduleOperation;
import software.ulpgc.presence.architecture.ports.AssignmentSerializer;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleSerializer;
import software.ulpgc.presence.architecture.ports.ScheduleStore;
import software.ulpgc.presence.infrastructure.adapters.HttpEmployeeDirectory;
import software.ulpgc.presence.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.presence.infrastructure.adapters.JsonAssignmentRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonAssignmentSerializer;
import software.ulpgc.presence.infrastructure.adapters.JsonEndDateDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleSerializer;
import software.ulpgc.presence.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlAssignmentStore;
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
        AssignmentStore assignments = new MySqlAssignmentStore(database).createTableIfMissing();
        ScheduleSerializer scheduleSerializer = new JsonScheduleSerializer();
        AssignmentSerializer assignmentSerializer = new JsonAssignmentSerializer();
        EmployeeDirectory employees = new HttpEmployeeDirectory(settings.employeeServiceUrl());
        IdGenerator idGenerator = new UuidIdGenerator();

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/schedules", context -> execute(context, new CreateScheduleOperation(
                new JsonScheduleRequestDeserializer(), new JsonScheduleDeserializer(), schedules, idGenerator, scheduleSerializer)));
        config.routes.get("/schedules", context -> execute(context, new ListSchedulesOperation(schedules, scheduleSerializer)));
        config.routes.get("/schedules/{id}", context -> execute(context, new RetrieveScheduleOperation(schedules, scheduleSerializer)));
        config.routes.post("/assignments", context -> execute(context, new AssignScheduleOperation(
                new JsonAssignmentRequestDeserializer(), schedules, employees, assignments, idGenerator, assignmentSerializer)));
        config.routes.get("/assignments", context -> execute(context, new ListAssignmentsOperation(assignments, assignmentSerializer)));
        config.routes.post("/assignments/{id}/end", context -> execute(context, new EndAssignmentOperation(new JsonEndDateDeserializer(), assignments)));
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
