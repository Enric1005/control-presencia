package software.ulpgc.presence.infrastructure;

import java.nio.file.Path;
import java.util.Map;

public record Settings(int port, String mysqlUrl, String mysqlUser, String mysqlPassword, Path datalakePath) {
    private static final String defaultPort = "8080";
    private static final String defaultMysqlUrl = "jdbc:mysql://localhost:3308/incident";
    private static final String defaultMysqlUser = "presence";
    private static final String defaultDatalakePath = "./datalake";

    public static Settings from(Map<String, String> environment) {
        return new Settings(
                Integer.parseInt(environment.getOrDefault("PORT", defaultPort)),
                environment.getOrDefault("MYSQL_URL", defaultMysqlUrl),
                environment.getOrDefault("MYSQL_USER", defaultMysqlUser),
                environment.getOrDefault("MYSQL_PASSWORD", ""),
                Path.of(environment.getOrDefault("DATALAKE_PATH", defaultDatalakePath)));
    }
}
