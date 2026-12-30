package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.DayResult;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DayResultTest {

    @Test
    void theDeviationIsWhatWasWorkedMinusWhatWasExpected() {
        assertThat(resultOf(Duration.ofHours(8)).deviation()).isEqualTo(Duration.ofHours(1));
        assertThat(resultOf(Duration.ofMinutes(409)).deviation()).isEqualTo(Duration.ofMinutes(-11));
    }

    private static DayResult resultOf(Duration counted) {
        return new DayResult(LocalDate.of(2027, 5, 3), Duration.ofHours(7), counted, 0, List.of());
    }
}
