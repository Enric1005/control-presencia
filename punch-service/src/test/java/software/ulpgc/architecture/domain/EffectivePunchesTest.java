package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.EffectivePunches;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class EffectivePunchesTest {
    private static final Instant at = Instant.parse("2027-05-03T15:00:00Z");
    private static final Punch original = punch("A", Optional.empty());
    private static final Punch correction = punch("B", Optional.of("A"));
    private static final Punch secondCorrection = punch("C", Optional.of("B"));
    private static final Punch untouched = punch("D", Optional.empty());

    @Test
    void withoutCorrectionsAllCount() {
        assertThat(new EffectivePunches(List.of(original, untouched)).list()).containsExactly(original, untouched);
    }

    @Test
    void theCorrectionCountsInsteadOfTheOriginal() {
        assertThat(new EffectivePunches(List.of(original, untouched, correction)).list())
                .containsExactly(untouched, correction);
    }

    @Test
    void onlyTheLastOfSeveralCorrectionsCounts() {
        assertThat(new EffectivePunches(List.of(secondCorrection, original, correction)).list())
                .containsExactly(secondCorrection);
    }

    @Test
    void withoutPunchesThereIsNothing() {
        assertThat(new EffectivePunches(List.of()).list()).isEmpty();
    }

    @Test
    void changingTheOriginalListDoesNotChangeIt() {
        List<Punch> punches = new ArrayList<>(List.of(original));
        EffectivePunches effective = new EffectivePunches(punches);
        punches.clear();
        assertThat(effective.list()).containsExactly(original);
    }

    private static Punch punch(String id, Optional<String> replacesId) {
        return new Punch(id, "ana", LocalDate.of(2027, 5, 3), at, PunchType.OUT, at, at, PunchOrigin.WEB,
                Optional.empty(), Optional.empty(), replacesId);
    }
}
