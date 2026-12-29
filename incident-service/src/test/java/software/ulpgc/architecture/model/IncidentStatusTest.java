package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.IncidentStatus;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.presence.architecture.model.IncidentStatus.ACCEPTED;
import static software.ulpgc.presence.architecture.model.IncidentStatus.CANCELLED;
import static software.ulpgc.presence.architecture.model.IncidentStatus.PENDING_JUSTIFICATION;
import static software.ulpgc.presence.architecture.model.IncidentStatus.PENDING_REVIEW;
import static software.ulpgc.presence.architecture.model.IncidentStatus.REJECTED;

class IncidentStatusTest {

    @Test
    void anIncidentIsJustifiedBeforeItIsReviewed() {
        assertThat(nextOf(PENDING_JUSTIFICATION)).containsExactly(PENDING_REVIEW, CANCELLED);
        assertThat(nextOf(PENDING_REVIEW)).containsExactly(ACCEPTED, REJECTED, CANCELLED);
    }

    @Test
    void aReviewedIncidentCanOnlyBeCancelled() {
        assertThat(nextOf(ACCEPTED)).containsExactly(CANCELLED);
        assertThat(nextOf(REJECTED)).containsExactly(CANCELLED);
    }

    @Test
    void aCancelledIncidentHasToBeJustifiedAgainWhenItComesBack() {
        assertThat(nextOf(CANCELLED)).containsExactly(PENDING_JUSTIFICATION);
    }

    private List<IncidentStatus> nextOf(IncidentStatus status) {
        return Arrays.stream(IncidentStatus.values()).filter(status::canBecome).toList();
    }
}
