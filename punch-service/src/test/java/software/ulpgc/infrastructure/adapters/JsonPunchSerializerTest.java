package software.ulpgc.infrastructure.adapters;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.infrastructure.adapters.JsonPunchSerializer;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonPunchSerializerTest {
    private static final String web = """
            {"id":"a","employeeId":"ana","workdayDate":"2027-05-03","slotStart":"2027-05-03T08:00:00Z","type":"IN",
             "at":"2027-05-03T07:55:00Z","recordedAt":"2027-05-03T07:55:00Z","origin":"WEB"}""";
    private static final String manual = """
            {"id":"b","employeeId":"ana","workdayDate":"2027-05-03","slotStart":"2027-05-03T08:00:00Z","type":"IN",
             "at":"2027-05-03T07:55:00Z","recordedAt":"2027-05-03T07:55:00Z","origin":"MANUAL",
             "authorId":"account","reason":"Se olvidó","replacesId":"a"}""";
    private final JsonPunchSerializer serializer = new JsonPunchSerializer();

    @Test
    void leavesOutWhatAPunchDoesNotHave() {
        Punch punch = punch("a", PunchOrigin.WEB, Optional.empty(), Optional.empty(), Optional.empty());
        assertThat(JsonParser.parseString(serializer.serialize(punch))).isEqualTo(JsonParser.parseString(web));
    }

    @Test
    void writesAListWithTheDataOfACorrection() {
        Punch punch = punch("a", PunchOrigin.WEB, Optional.empty(), Optional.empty(), Optional.empty());
        Punch correction = punch("b", PunchOrigin.MANUAL, Optional.of("account"), Optional.of("Se olvidó"), Optional.of("a"));
        assertThat(JsonParser.parseString(serializer.serialize(List.of(punch, correction))))
                .isEqualTo(JsonParser.parseString("[" + web + "," + manual + "]"));
        assertThat(serializer.serialize(List.of())).isEqualTo("[]");
    }

    private static Punch punch(String id, PunchOrigin origin, Optional<String> author, Optional<String> reason, Optional<String> replaces) {
        Instant at = Instant.parse("2027-05-03T07:55:00Z");
        return new Punch(id, "ana", LocalDate.of(2027, 5, 3), Instant.parse("2027-05-03T08:00:00Z"), PunchType.IN, at, at,
                origin, author, reason, replaces);
    }
}
