package software.ulpgc.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.infrastructure.Settings;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SettingsTest {

    @Test
    void usesDefaultsForLocalDevelopment() {
        assertThat(Settings.from(Map.of())).isEqualTo(new Settings(8080, "jdbc:mysql://localhost:3308/schedule", "presence", "",
                "http://nginx/internal/employee-service", "http://nginx/internal/center-service"));
    }

    @Test
    void readsTheValuesFromTheEnvironment() {
        Settings settings = Settings.from(Map.of(
                "PORT", "9090", "MYSQL_URL", "jdbc:mysql://mysql:3306/schedule", "MYSQL_USER", "user", "MYSQL_PASSWORD", "secret",
                "EMPLOYEE_SERVICE_URL", "http://employees", "CENTER_SERVICE_URL", "http://centers"));

        assertThat(settings).isEqualTo(new Settings(9090, "jdbc:mysql://mysql:3306/schedule", "user", "secret",
                "http://employees", "http://centers"));
    }
}
