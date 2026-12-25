package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.TeamRequest;

import static org.assertj.core.api.Assertions.assertThat;

class TeamRequestTest {

    @Test
    void theNameHasBetween1And100Characters() {
        assertThat(new TeamRequest("a".repeat(100)).hasValidName()).isTrue();
        assertThat(new TeamRequest("a".repeat(101)).hasValidName()).isFalse();
        assertThat(new TeamRequest(" ").hasValidName()).isFalse();
    }
}
