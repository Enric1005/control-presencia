package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.TeamMembership;
import software.ulpgc.presence.infrastructure.adapters.JsonTeamMembershipSerializer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonTeamMembershipSerializerTest {
    private final TeamMembership open = new TeamMembership("1", "ana", "bar", LocalDate.of(2027, 1, 10), Optional.empty());
    private final JsonTeamMembershipSerializer serializer = new JsonTeamMembershipSerializer();

    @Test
    void writesTheLastDayOnlyWhenThereIsOne() {
        assertThat(serializer.serialize(List.of(open, open.endingOn(LocalDate.of(2027, 5, 31))))).isEqualTo(
                "[{\"employeeId\":\"ana\",\"teamId\":\"bar\",\"from\":\"2027-01-10\"},"
                        + "{\"employeeId\":\"ana\",\"teamId\":\"bar\",\"from\":\"2027-01-10\",\"to\":\"2027-05-31\"}]");
        assertThat(serializer.serialize(List.of())).isEqualTo("[]");
    }
}
