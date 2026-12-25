package software.ulpgc.architecture.model.exception;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.exception.SavedException;
import software.ulpgc.presence.architecture.model.exception.ScheduleException;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SavedExceptionTest {
    private static final LocalDate first = LocalDate.of(2027, 8, 1);

    @Test
    void hasStartedFromItsFirstDay() {
        SavedException saved = new SavedException("1", new ScheduleException("ana", first, first.plusDays(5), "Vacaciones", List.of()));
        assertThat(saved.hasStartedOn(first)).isTrue();
        assertThat(saved.hasStartedOn(first.minusDays(1))).isFalse();
    }
}
