package software.ulpgc.presence.infrastructure;

import java.util.Map;

public record Settings(int port, String mysqlUrl, String mysqlUser, String mysqlPassword, String centerServiceUrl,
                       String authServiceUrl) {
    private static final String defaultPort = "8080";
    private static final String defaultMysqlUrl = "jdbc:mysql://localhost:3308/employee";
    private static final String defaultMysqlUser = "presence";
    private static final String defaultCenterServiceUrl = "http://nginx/internal/center-service";
    private static final String defaultAuthServiceUrl = "http://nginx/internal/auth-service";

    public static Settings from(Map<String, String> environment) {
        return new Settings(
                Integer.parseInt(environment.getOrDefault("PORT", defaultPort)),
                environment.getOrDefault("MYSQL_URL", defaultMysqlUrl),
                environment.getOrDefault("MYSQL_USER", defaultMysqlUser),
                environment.getOrDefault("MYSQL_PASSWORD", ""),
                environment.getOrDefault("CENTER_SERVICE_URL", defaultCenterServiceUrl),
                environment.getOrDefault("AUTH_SERVICE_URL", defaultAuthServiceUrl));
    }
}
