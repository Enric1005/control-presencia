package software.ulpgc.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.infrastructure.Settings;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SettingsTest {

    @Test
    void usesDefaultsForLocalDevelopment() {
        assertThat(Settings.from(Map.of())).isEqualTo(new Settings(8080, "jdbc:mysql://localhost:3308/auth", "presence", "", ""));
    }

    @Test
    void readsTheValuesFromTheEnvironment() {
        Settings settings = Settings.from(Map.of(
                "PORT", "9090", "MYSQL_URL", "jdbc:mysql://mysql:3306/auth", "MYSQL_USER", "user", "MYSQL_PASSWORD", "secret",
                "INITIAL_MANAGER_PASSWORD", "initial"));

        assertThat(settings).isEqualTo(new Settings(9090, "jdbc:mysql://mysql:3306/auth", "user", "secret", "initial"));
    }
}
