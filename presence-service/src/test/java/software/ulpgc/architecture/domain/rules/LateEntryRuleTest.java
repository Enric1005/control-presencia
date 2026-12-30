package software.ulpgc.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.rules.IncidentRule;
import software.ulpgc.presence.architecture.domain.rules.LateEntryRule;
import software.ulpgc.presence.architecture.model.IncidentType;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.AttendanceExamples.attendance;
import static software.ulpgc.architecture.domain.AttendanceExamples.in;
import static software.ulpgc.architecture.domain.AttendanceExamples.margin;
import static software.ulpgc.architecture.domain.AttendanceExamples.out;

class LateEntryRuleTest {
    private final IncidentRule rule = new LateEntryRule(margin);

    @Test
    void elevenMinutesLateIsAnIncidentButTenAreNot() {
        assertThat(rule.appliesTo(attendance(in("08:10")))).isFalse();
        assertThat(rule.appliesTo(attendance(in("08:11")))).isTrue();
        assertThat(rule.type()).isEqualTo(IncidentType.LATE_ENTRY);
    }

    @Test
    void comingBackFromABreakIsNotALateEntry() {
        assertThat(rule.appliesTo(attendance(in("08:00"), out("11:00"), in("11:30")))).isFalse();
    }

    @Test
    void withoutAnEntryItIsNotLate() {
        assertThat(rule.appliesTo(attendance())).isFalse();
    }
}
