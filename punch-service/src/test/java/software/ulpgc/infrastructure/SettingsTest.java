package software.ulpgc.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.infrastructure.Settings;

import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SettingsTest {

    @Test
    void usesDefaultsForLocalDevelopment() {
        assertThat(Settings.from(Map.of())).isEqualTo(new Settings(8080, "jdbc:mysql://localhost:3308/punch", "presence", "",
                "http://nginx/internal/schedule-service", Path.of("./datalake")));
    }

    @Test
    void readsTheValuesFromTheEnvironment() {
        Settings settings = Settings.from(Map.of(
                "PORT", "9090", "MYSQL_URL", "jdbc:mysql://mysql:3306/punch", "MYSQL_USER", "user", "MYSQL_PASSWORD", "secret",
                "SCHEDULE_SERVICE_URL", "http://schedules", "DATALAKE_PATH", "/datalake"));

        assertThat(settings).isEqualTo(new Settings(9090, "jdbc:mysql://mysql:3306/punch", "user", "secret", "http://schedules", Path.of("/datalake")));
    }
}
