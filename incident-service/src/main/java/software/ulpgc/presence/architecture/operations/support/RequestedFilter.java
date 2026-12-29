package software.ulpgc.presence.architecture.operations.support;

import software.ulpgc.presence.architecture.model.IncidentFilter;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.ports.Operation;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

public class RequestedFilter {

    private RequestedFilter() {
    }

    public static Optional<IncidentFilter> in(Operation.Input input) {
        try {
            return Optional.of(filterIn(input));
        } catch (IllegalArgumentException | NoSuchElementException exception) {
            return Optional.empty();
        }
    }

    private static IncidentFilter filterIn(Operation.Input input) {
        return new IncidentFilter(
                input.queryParam("employeeId"),
                input.queryParam("status").map(IncidentStatus::valueOf),
                input.queryParam("type").map(IncidentType::valueOf),
                input.queryParam("from").map(RequestedFilter::dateIn),
                input.queryParam("to").map(RequestedFilter::dateIn));
    }

    private static LocalDate dateIn(String text) {
        return RequestedDate.in(text).orElseThrow();
    }
}
