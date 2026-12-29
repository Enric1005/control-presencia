package software.ulpgc.presence.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.presence.architecture.operations.ChangeTeamOperation;
import software.ulpgc.presence.architecture.operations.CreateEmployeeOperation;
import software.ulpgc.presence.architecture.operations.CreateTeamOperation;
import software.ulpgc.presence.architecture.operations.DeactivateEmployeeOperation;
import software.ulpgc.presence.architecture.operations.HealthOperation;
import software.ulpgc.presence.architecture.operations.ListEmployeesOperation;
import software.ulpgc.presence.architecture.operations.ListTeamMembershipsOperation;
import software.ulpgc.presence.architecture.operations.ListTeamsOperation;
import software.ulpgc.presence.architecture.operations.ManagerOnlyOperation;
import software.ulpgc.presence.architecture.operations.RetrieveEmployeeOperation;
import software.ulpgc.presence.architecture.ports.AccountDirectory;
import software.ulpgc.presence.architecture.ports.CenterDirectory;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.EmployeeSerializer;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.TeamMembershipStore;
import software.ulpgc.presence.architecture.ports.TeamSerializer;
import software.ulpgc.presence.architecture.ports.TeamStore;
import software.ulpgc.presence.infrastructure.adapters.HttpAccountDirectory;
import software.ulpgc.presence.infrastructure.adapters.HttpCenterDirectory;
import software.ulpgc.presence.infrastructure.adapters.JavalinContextInput;
import software.ulpgc.presence.infrastructure.adapters.JsonEmployeeRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonEmployeeSerializer;
import software.ulpgc.presence.infrastructure.adapters.JsonTeamChangeDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonTeamMembershipSerializer;
import software.ulpgc.presence.infrastructure.adapters.JsonTeamRequestDeserializer;
import software.ulpgc.presence.infrastructure.adapters.JsonTeamSerializer;
import software.ulpgc.presence.infrastructure.adapters.SixDigitCodeGenerator;
import software.ulpgc.presence.infrastructure.adapters.SystemClock;
import software.ulpgc.presence.infrastructure.adapters.UuidIdGenerator;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlDatabase;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlEmployeeStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlTeamMembershipStore;
import software.ulpgc.presence.infrastructure.adapters.persistence.MySqlTeamStore;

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
        TeamStore teams = new MySqlTeamStore(database).createTableIfMissing();
        EmployeeStore employees = new MySqlEmployeeStore(database).createTableIfMissing();
        TeamMembershipStore memberships = new MySqlTeamMembershipStore(database).createTableIfMissing();
        TeamSerializer teamSerializer = new JsonTeamSerializer();
        EmployeeSerializer employeeSerializer = new JsonEmployeeSerializer();
        CenterDirectory centers = new HttpCenterDirectory(settings.centerServiceUrl());
        AccountDirectory accounts = new HttpAccountDirectory(settings.authServiceUrl());
        IdGenerator idGenerator = new UuidIdGenerator();
        Clock clock = new SystemClock();

        config.routes.get("/health", context -> execute(context, new HealthOperation()));
        config.routes.post("/teams", context -> execute(context, new CreateTeamOperation(
                new JsonTeamRequestDeserializer(), teams, idGenerator, teamSerializer)));
        config.routes.get("/teams", context -> execute(context, new ListTeamsOperation(teams, teamSerializer)));
        config.routes.post("/employees", context -> execute(context, new CreateEmployeeOperation(
                new JsonEmployeeRequestDeserializer(), centers, employees, accounts, idGenerator,
                new SixDigitCodeGenerator(), employeeSerializer)));
        config.routes.get("/employees", context -> execute(context, new ListEmployeesOperation(employees, employeeSerializer)));
        config.routes.get("/employees/{id}", context -> execute(context, new RetrieveEmployeeOperation(employees, employeeSerializer)));
        config.routes.post("/employees/{id}/deactivation", context -> execute(context, new DeactivateEmployeeOperation(
                employees, accounts, memberships, centers, clock)));
        config.routes.put("/employees/{id}/team", context -> execute(context, new ChangeTeamOperation(
                new JsonTeamChangeDeserializer(), employees, clock, centers, memberships, teams, idGenerator)));
        config.routes.get("/team-memberships", context -> execute(context, new ListTeamMembershipsOperation(
                memberships, new JsonTeamMembershipSerializer())));
        config.routes.get("/teams/memberships", context -> execute(context, new ManagerOnlyOperation(
                new ListTeamMembershipsOperation(memberships, new JsonTeamMembershipSerializer()))));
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
