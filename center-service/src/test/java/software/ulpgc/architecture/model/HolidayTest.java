package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Holiday;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class HolidayTest {

    @Test
    void acceptsANameOfUpTo100Characters() {
        assertThat(holidayNamed("a".repeat(100)).hasValidName()).isTrue();
        assertThat(holidayNamed("a".repeat(101)).hasValidName()).isFalse();
    }

    @Test
    void rejectsABlankName() {
        assertThat(holidayNamed("  ").hasValidName()).isFalse();
    }

    private Holiday holidayNamed(String name) {
        return new Holiday(LocalDate.of(2027, 5, 3), name);
    }
}
