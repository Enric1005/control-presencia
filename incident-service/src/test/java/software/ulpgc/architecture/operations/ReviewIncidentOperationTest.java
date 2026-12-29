package software.ulpgc.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Incident;
import software.ulpgc.presence.architecture.model.IncidentChange;
import software.ulpgc.presence.architecture.model.IncidentStatus;
import software.ulpgc.presence.architecture.model.ReviewRequest;
import software.ulpgc.presence.architecture.operations.ReviewIncidentOperation;
import software.ulpgc.presence.architecture.operations.support.IncidentEvents;
import software.ulpgc.presence.architecture.ports.IncidentStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.operations.IncidentExamples.justifiedIncident;
import static software.ulpgc.architecture.operations.IncidentExamples.now;
import static software.ulpgc.architecture.operations.IncidentExamples.openIncident;

class ReviewIncidentOperationTest {
    private static final Optional<ReviewRequest> acceptance = Optional.of(new ReviewRequest(IncidentStatus.ACCEPTED, Optional.of("De acuerdo")));
    private static final Optional<ReviewRequest> rejection = Optional.of(new ReviewRequest(IncidentStatus.REJECTED, Optional.empty()));
    private final IncidentStore store = new InMemoryIncidentStore();
    private final List<Incident> published = new ArrayList<>();
    private final IncidentEvents events = new IncidentEvents(List.of(published::add));

    @Test
    void aManagerAcceptsAJustifiedIncident() {
        store.add(justifiedIncident());

        assertThat(review(acceptance)).isEqualTo(Operation.Output.ok("incident-1:ACCEPTED"));
        assertThat(saved().changes().getLast())
                .isEqualTo(new IncidentChange(IncidentStatus.ACCEPTED, Optional.of("account-9"), Optional.of("De acuerdo"), now));
        assertThat(published).containsExactly(saved());
    }

    @Test
    void aManagerRejectsWithoutAComment() {
        store.add(justifiedIncident());

        assertThat(review(rejection)).isEqualTo(Operation.Output.ok("incident-1:REJECTED"));
    }

    @Test
    void anEmployeeCannotReview() {
        store.add(justifiedIncident());

        assertThat(review(acceptance, "EMPLOYEE", "employee-9", store)).isEqualTo(Operation.Output.forbidden(ReviewIncidentOperation.managerReason));
        assertThat(saved()).isEqualTo(justifiedIncident());
    }

    @Test
    void aManagerCannotReviewTheirOwnIncidents() {
        store.add(justifiedIncident());

        assertThat(review(acceptance, "MANAGER", "employee-1", store)).isEqualTo(Operation.Output.forbidden(ReviewIncidentOperation.ownReason));
        assertThat(saved()).isEqualTo(justifiedIncident());
    }

    @Test
    void theDecisionAndTheIncidentAreRequired() {
        assertThat(review(Optional.empty())).isEqualTo(Operation.Output.badRequest(ReviewIncidentOperation.missingReason));
        assertThat(review(acceptance)).isEqualTo(Operation.Output.notFound(ReviewIncidentOperation.unknownReason));
    }

    @Test
    void anIncidentWithoutJustificationCannotBeReviewed() {
        store.add(openIncident());

        assertThat(review(acceptance)).isEqualTo(Operation.Output.conflict(ReviewIncidentOperation.statusReason));
        assertThat(saved()).isEqualTo(openIncident());
    }

    @Test
    void anIncidentIsReviewedOnlyOnce() {
        store.add(justifiedIncident());
        review(acceptance);

        assertThat(review(rejection)).isEqualTo(Operation.Output.conflict(ReviewIncidentOperation.statusReason));
        assertThat(saved().status()).isEqualTo(IncidentStatus.ACCEPTED);
    }

    @Test
    void warnsWhenSomeoneElseReviewedItMeanwhile() {
        assertThat(review(acceptance, "MANAGER", "employee-9", new OvertakenIncidentStore(justifiedIncident())))
                .isEqualTo(Operation.Output.conflict(ReviewIncidentOperation.changedReason));
        assertThat(published).isEmpty();
    }

    private Incident saved() {
        return store.find("incident-1").orElseThrow();
    }

    private Operation.Output review(Optional<ReviewRequest> review) {
        return review(review, "MANAGER", "employee-9", store);
    }

    private Operation.Output review(Optional<ReviewRequest> review, String role, String employeeId, IncidentStore store) {
        return new ReviewIncidentOperation(body -> review, store, () -> now, new FakeIncidentSerializer(), events)
                .execute(new FakeInput("", Map.of("id", "incident-1"), Map.of(),
                        Map.of("X-Role", role, "X-Account-Id", "account-9", "X-Employee-Id", employeeId)));
    }
}
