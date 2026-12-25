package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.assignment.AssignmentRequest;
import software.ulpgc.presence.infrastructure.adapters.JsonAssignmentRequestDeserializer;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class JsonAssignmentRequestDeserializerTest {
    private static final LocalDate mayFirst = LocalDate.of(2027, 5, 1);
    private final JsonAssignmentRequestDeserializer deserializer = new JsonAssignmentRequestDeserializer();

    @Test
    void readsAnAssignmentForAnEmployeeOrATeam() {
        assertThat(deserializer.deserialize("{\"scheduleId\":\"office\",\"employeeId\":\"ana\",\"from\":\"2027-05-01\",\"to\":\"2027-05-01\"}"))
                .contains(new AssignmentRequest("office", Optional.of("ana"), Optional.empty(), mayFirst, Optional.of(mayFirst)));
        assertThat(deserializer.deserialize("{\"scheduleId\":\"office\",\"employeeId\":null,\"teamId\":\"bar\",\"from\":\"2027-05-01\"}"))
                .contains(new AssignmentRequest("office", Optional.empty(), Optional.of("bar"), mayFirst, Optional.empty()));
    }

    @Test
    void missingDataWrongDatesOrBrokenJsonAreEmpty() {
        assertThat(deserializer.deserialize("{\"employeeId\":\"ana\",\"from\":\"2027-05-01\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"scheduleId\":\"office\",\"employeeId\":\"ana\"}")).isEmpty();
        assertThat(deserializer.deserialize("{\"scheduleId\":\"office\",\"employeeId\":\"ana\",\"from\":\"2027-05-01\",\"to\":\"junio\"}")).isEmpty();
        assertThat(deserializer.deserialize("{")).isEmpty();
    }
}
