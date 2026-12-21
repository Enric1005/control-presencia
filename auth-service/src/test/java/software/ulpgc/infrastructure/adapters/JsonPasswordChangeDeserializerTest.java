package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.PasswordChange;
import software.ulpgc.presence.infrastructure.adapters.JsonPasswordChangeDeserializer;

import static org.assertj.core.api.Assertions.assertThat;

class JsonPasswordChangeDeserializerTest {
    private final JsonPasswordChangeDeserializer deserializer = new JsonPasswordChangeDeserializer();

    @Test
    void readsBothPasswordsWithTheirSpaces() {
        assertThat(deserializer.deserialize("{\"currentPassword\":\" 12345678\",\"newPassword\":\"abcd efgh \"}"))
                .contains(new PasswordChange(" 12345678", "abcd efgh "));
    }

    @Test
    void incompleteOrUnreadableRequestsAreEmpty() {
        assertThat(deserializer.deserialize("{\"currentPassword\":\"12345678\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"currentPassword\":\"\",\"newPassword\":\"abcdefgh\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"currentPassword\":\"12345678\",\"newPassword\":\"\"}")).isEmpty();
        assertThat(deserializer.deserialize("not json")).isEmpty();
    }
}
