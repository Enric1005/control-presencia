package software.ulpgc.presence.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.architecture.operations.AssignScheduleOperation;
import software.ulpgc.presence.architecture.operations.CreateExceptionOperation;
import software.ulpgc.presence.architecture.operations.CreateGuardOperation;
import software.ulpgc.presence.architecture.operations.CreateScheduleOperation;
import software.ulpgc.presence.architecture.operations.EndAssignmentOperation;
import software.ulpgc.presence.architecture.operations.HealthOperation;
import software.ulpgc.presence.architecture.operations.ListAssignmentsOperation;
import software.ulpgc.presence.architecture.operations.ListDailyWorkdaysOperation;
import software.ulpgc.presence.architecture.operations.ListExceptionsOperation;
import software.ulpgc.presence.architecture.operations.ListGuardsOperation;
import software.ulpgc.presence.architecture.operations.ListSchedulesOperation;
import software.ulpgc.presence.architecture.operations.RemoveExceptionOperation;
import software.ulpgc.presence.architecture.operations.RemoveGuardOperation;
import software.ulpgc.presence.architecture.operations.RetrieveScheduleOperation;
import software.ulpgc.presence.architecture.operations.RetrieveWorkdaysOperation;
import software.ulpgc.presence.architecture.operations.support.EmployeeScheduleReader;
import software.ulpgc.presence.architecture.ports.AssignmentSerializer;
import software.ulpgc.presence.architecture.ports.AssignmentStore;
import software.ulpgc.presence.architecture.ports.CenterDirectory;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.architecture.ports.ExceptionSerializer;
import software.ulpgc.presence.architecture.ports.ExceptionStore;
import software.ulpgc.presence.architecture.ports.GuardSerializer;
import software.ulpgc.presence.architecture.ports.GuardStore;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.ScheduleDeserializer;
import software.ulpgc.presence.architecture.ports.ScheduleSerializer;
import software.ulpgc.presence.architecture.ports.ScheduleStore;
import software.ulpgc.presence.architecture.ports.WorkdaySerializer;
import software.ulpgc.presence.infrastructure.adapters.HttpCenterDirectory;
import software.ulpgc.presence.infrastructure.adapters.HttpEmployeeDirectory;
import software.ulpgc.presence.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.presence.infrastructure.adapters.JsonAssignmentRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonAssignmentSerializer;
import software.ulpgc.presence.infrastructure.adapters.JsonEndDateDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonExceptionRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonExceptionSerializer;
import software.ulpgc.presence.infrastructure.adapters.JsonGuardRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonGuardSerializer;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonScheduleSerializer;
import software.ulpgc.presence.infrastructure.adapters.JsonWorkdaySerializer;
import software.ulpgc.presence.infrastructure.adapters.SystemClock;
import software.ulpgc.presence.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlAssignmentStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlExceptionStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlGuardStore;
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
        GuardStore guards = new MySqlGuardStore(database).createTableIfMissing();
        ExceptionStore exceptions = new MySqlExceptionStore(database).createTableIfMissing();
        ScheduleDeserializer scheduleDeserializer = new JsonScheduleDeserializer();
        ScheduleSerializer scheduleSerializer = new JsonScheduleSerializer();
        AssignmentSerializer assignmentSerializer = new JsonAssignmentSerializer();
        GuardSerializer guardSerializer = new JsonGuardSerializer();
        ExceptionSerializer exceptionSerializer = new JsonExceptionSerializer();
        WorkdaySerializer workdaySerializer = new JsonWorkdaySerializer();
        EmployeeDirectory employees = new HttpEmployeeDirectory(settings.employeeServiceUrl());
        CenterDirectory centers = new HttpCenterDirectory(settings.centerServiceUrl());
        IdGenerator idGenerator = new UuidIdGenerator();
        Clock clock = new SystemClock();
        EmployeeScheduleReader reader = new EmployeeScheduleReader(
                schedules, scheduleDeserializer, assignments, exceptions, guards, employees, centers);

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/schedules", context -> execute(context, new CreateScheduleOperation(
                new JsonScheduleRequestDeserializer(), scheduleDeserializer, schedules, idGenerator, scheduleSerializer)));
        config.routes.get("/schedules", context -> execute(context, new ListSchedulesOperation(schedules, scheduleSerializer)));
        config.routes.get("/schedules/{id}", context -> execute(context, new RetrieveScheduleOperation(schedules, scheduleSerializer)));
        config.routes.post("/assignments", context -> execute(context, new AssignScheduleOperation(
                new JsonAssignmentRequestDeserializer(), schedules, employees, assignments, idGenerator, assignmentSerializer)));
        config.routes.get("/assignments", context -> execute(context, new ListAssignmentsOperation(assignments, assignmentSerializer)));
        config.routes.post("/assignments/{id}/end", context -> execute(context, new EndAssignmentOperation(new JsonEndDateDeserializer(), assignments)));
        config.routes.post("/guards", context -> execute(context, new CreateGuardOperation(
                new JsonGuardRequestDeserializer(), employees, guards, idGenerator, guardSerializer)));
        config.routes.get("/guards", context -> execute(context, new ListGuardsOperation(guards, guardSerializer)));
        config.routes.delete("/guards/{id}", context -> execute(context, new RemoveGuardOperation(guards, clock)));
        config.routes.post("/exceptions", context -> execute(context, new CreateExceptionOperation(
                new JsonExceptionRequestDeserializer(), employees, exceptions, idGenerator, exceptionSerializer)));
        config.routes.get("/exceptions", context -> execute(context, new ListExceptionsOperation(exceptions, exceptionSerializer)));
        config.routes.delete("/exceptions/{id}", context -> execute(context, new RemoveExceptionOperation(exceptions, employees, centers, clock)));
        config.routes.get("/workdays", context -> execute(context, new RetrieveWorkdaysOperation(employees, reader, workdaySerializer)));
        config.routes.get("/daily-workdays", context -> execute(context, new ListDailyWorkdaysOperation(employees, reader, workdaySerializer)));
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
