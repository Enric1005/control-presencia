package software.ulpgc.presence.infrastructure;

import java.util.Map;

public record Settings(int port, String mysqlUrl, String mysqlUser, String mysqlPassword) {
    private static final String defaultPort = "8080";
    private static final String defaultMysqlUrl = "jdbc:mysql://localhost:3308/employee";
    private static final String defaultMysqlUser = "presence";

    public static Settings from(Map<String, String> environment) {
        return new Settings(
                Integer.parseInt(environment.getOrDefault("PORT", defaultPort)),
                environment.getOrDefault("MYSQL_URL", defaultMysqlUrl),
                environment.getOrDefault("MYSQL_USER", defaultMysqlUser),
                environment.getOrDefault("MYSQL_PASSWORD", ""));
    }
}
