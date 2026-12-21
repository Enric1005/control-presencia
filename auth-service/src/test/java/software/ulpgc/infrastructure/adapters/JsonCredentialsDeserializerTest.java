package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Credentials;
import software.ulpgc.presence.infrastructure.adapters.JsonCredentialsDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

class JsonCredentialsDeserializerTest {
    private final JsonCredentialsDeserializer deserializer = new JsonCredentialsDeserializer();

    @Test
    void readsTheEmailWithoutSpacesAroundAndThePasswordAsItIs() {
        assertThat(deserializer.deserialize("{\"email\":\" ana@example.com \",\"password\":\" 1234567 \"}"))
                .contains(new Credentials("ana@example.com", " 1234567 "));
    }

    @Test
    void incompleteOrUnreadableCredentialsAreEmpty() {
        assertThat(deserializer.deserialize("{\"email\":\"ana@example.com\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"email\":\" \",\"password\":\"12345678\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"email\":\"ana@example.com\",\"password\":\"\"}")).isEmpty();
        assertThat(deserializer.deserialize("not json")).isEmpty();
        assertThat(deserializer.deserialize("")).isEmpty();
    }
}
