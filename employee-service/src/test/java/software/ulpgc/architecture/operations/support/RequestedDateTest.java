package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RequestedDateTest {

    @Test
    void readsADateWithAFourDigitYear() {
        assertThat(RequestedDate.in("2027-06-01")).contains(LocalDate.of(2027, 6, 1));
        assertThat(RequestedDate.in("1000-01-01")).isPresent();
        assertThat(RequestedDate.in("9999-12-31")).isPresent();
    }

    @Test
    void anythingElseIsEmpty() {
        assertThat(RequestedDate.in("2027-02-30")).isEmpty();
        assertThat(RequestedDate.in("01/06/2027")).isEmpty();
        assertThat(RequestedDate.in("0999-12-31")).isEmpty();
        assertThat(RequestedDate.in("+10000-01-01")).isEmpty();
    }
}
