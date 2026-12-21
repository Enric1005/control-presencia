package software.ulpgc.presence.infrastructure;

import java.util.Map;

public record Settings(int port) {
    private static final String defaultPort = "8080";

    public static Settings from(Map<String, String> environment) {
        return new Settings(Integer.parseInt(environment.getOrDefault("PORT", defaultPort)));
    }
}
