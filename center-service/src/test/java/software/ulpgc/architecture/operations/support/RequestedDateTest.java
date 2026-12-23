package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RequestedDateTest {

    @Test
    void readsADate() {
        assertThat(RequestedDate.in("2027-05-03")).contains(LocalDate.of(2027, 5, 3));
    }

    @Test
    void aWrongDateIsEmpty() {
        assertThat(RequestedDate.in("2027-02-30")).isEmpty();
        assertThat(RequestedDate.in("mañana")).isEmpty();
        assertThat(RequestedDate.in("+12345-01-01")).isEmpty();
    }
}
