package software.ulpgc.architecture.model.schedule;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.schedule.ScheduleRequest;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleRequestTest {

    @Test
    void theNameHasBetween1And100Characters() {
        assertThat(new ScheduleRequest("a".repeat(100), "{}").hasValidName()).isTrue();
        assertThat(new ScheduleRequest("a".repeat(101), "{}").hasValidName()).isFalse();
        assertThat(new ScheduleRequest(" ", "{}").hasValidName()).isFalse();
    }
}
