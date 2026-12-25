package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.assignment.Assignment;
import software.ulpgc.presence.architecture.model.assignment.SavedAssignment;
import software.ulpgc.presence.infrastructure.adapters.JsonAssignmentSerializer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonAssignmentSerializerTest {
    private static final LocalDate mayFirst = LocalDate.of(2027, 5, 1);
    private static final SavedAssignment ana = new SavedAssignment("1", Assignment.forEmployee("office", "ana", mayFirst, Optional.of(mayFirst)));
    private static final SavedAssignment bar = new SavedAssignment("2", Assignment.forTeam("office", "bar", mayFirst, Optional.empty()));
    private static final String anaJson = "{\"id\":\"1\",\"scheduleId\":\"office\",\"employeeId\":\"ana\",\"from\":\"2027-05-01\",\"to\":\"2027-05-01\"}";
    private static final String barJson = "{\"id\":\"2\",\"scheduleId\":\"office\",\"teamId\":\"bar\",\"from\":\"2027-05-01\"}";
    private final JsonAssignmentSerializer serializer = new JsonAssignmentSerializer();

    @Test
    void writesOnlyWhatThereIs() {
        assertThat(serializer.serialize(ana)).isEqualTo(anaJson);
        assertThat(serializer.serialize(List.of(ana, bar))).isEqualTo("[" + anaJson + "," + barJson + "]");
    }
}
