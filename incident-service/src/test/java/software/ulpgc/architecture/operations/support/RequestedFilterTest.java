package software.ulpgc.architecture.operations.support;

import org.junit.jupiter.api.Test;
import software.ulpgc.architecture.operations.FakeInput;
import software.ulpgc.presence.architecture.model.IncidentFilter;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.operations.support.RequestedFilter;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RequestedFilterTest {

    @Test
    void whatIsNotAskedStaysEmpty() {
        assertThat(filterOf(Map.of())).contains(new IncidentFilter(
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));
    }

    @Test
    void readsEveryFilter() {
        assertThat(filterOf(Map.of("employeeId", "employee-1", "status", "ACCEPTED", "type", "ABSENCE", "from", "2027-05-01", "to", "2027-05-31")))
                .contains(new IncidentFilter(Optional.of("employee-1"), Optional.of(IncidentStatus.ACCEPTED), Optional.of(IncidentType.ABSENCE),
                        Optional.of(LocalDate.of(2027, 5, 1)), Optional.of(LocalDate.of(2027, 5, 31))));
    }

    @Test
    void aValueThatDoesNotExistMakesTheFilterInvalid() {
        assertThat(filterOf(Map.of("status", "HOLA"))).isEmpty();
        assertThat(filterOf(Map.of("type", ""))).isEmpty();
        assertThat(filterOf(Map.of("from", "03/05/2027"))).isEmpty();
        assertThat(filterOf(Map.of("to", "2027-02-30"))).isEmpty();
        assertThat(filterOf(Map.of("to", "+10000-01-01"))).isEmpty();
    }

    private Optional<IncidentFilter> filterOf(Map<String, String> filters) {
        return RequestedFilter.in(new FakeInput("", Map.of(), filters, Map.of()));
    }
}
