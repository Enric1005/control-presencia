package software.ulpgc.presence.infrastructure;

import java.util.Map;

public record Settings(int port, String mysqlUrl, String mysqlUser, String mysqlPassword, String employeeServiceUrl,
                       String centerServiceUrl) {
    private static final String defaultPort = "8080";
    private static final String defaultMysqlUrl = "jdbc:mysql://localhost:3308/schedule";
    private static final String defaultMysqlUser = "presence";
    private static final String defaultEmployeeServiceUrl = "http://nginx/internal/employee-service";
    private static final String defaultCenterServiceUrl = "http://nginx/internal/center-service";

    public static Settings from(Map<String, String> environment) {
        return new Settings(
                Integer.parseInt(environment.getOrDefault("PORT", defaultPort)),
                environment.getOrDefault("MYSQL_URL", defaultMysqlUrl),
                environment.getOrDefault("MYSQL_USER", defaultMysqlUser),
                environment.getOrDefault("MYSQL_PASSWORD", ""),
                environment.getOrDefault("EMPLOYEE_SERVICE_URL", defaultEmployeeServiceUrl),
                environment.getOrDefault("CENTER_SERVICE_URL", defaultCenterServiceUrl));
    }
}
