package software.ulpgc.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.infrastructure.Settings;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SettingsTest {

    @Test
    void usesDefaultsForLocalDevelopment() {
        assertThat(Settings.from(Map.of())).isEqualTo(new Settings(8080, "jdbc:mysql://localhost:3308/employee", "presence", "",
                "http://nginx/internal/center-service", "http://nginx/internal/auth-service"));
    }

    @Test
    void readsTheValuesFromTheEnvironment() {
        Settings settings = Settings.from(Map.of(
                "PORT", "9090", "MYSQL_URL", "jdbc:mysql://mysql:3306/employee", "MYSQL_USER", "user", "MYSQL_PASSWORD", "secret",
                "CENTER_SERVICE_URL", "http://centers", "AUTH_SERVICE_URL", "http://accounts"));

        assertThat(settings).isEqualTo(new Settings(9090, "jdbc:mysql://mysql:3306/employee", "user", "secret", "http://centers", "http://accounts"));
    }
}
