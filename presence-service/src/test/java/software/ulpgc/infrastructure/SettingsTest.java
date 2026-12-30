package software.ulpgc.infrastructure;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.infrastructure.Settings;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SettingsTest {

    @Test
    void usesTheDefaultPortForLocalDevelopment() {
        assertThat(Settings.from(Map.of())).isEqualTo(new Settings(8080));
    }

    @Test
    void readsThePortFromTheEnvironment() {
        assertThat(Settings.from(Map.of("PORT", "9090"))).isEqualTo(new Settings(9090));
    }
}
