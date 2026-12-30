package software.ulpgc.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.rules.IncidentRule;
import software.ulpgc.presence.architecture.domain.rules.LateExitRule;
import software.ulpgc.presence.architecture.model.IncidentType;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.AttendanceExamples.attendance;
import static software.ulpgc.architecture.domain.AttendanceExamples.automaticOut;
import static software.ulpgc.architecture.domain.AttendanceExamples.in;
import static software.ulpgc.architecture.domain.AttendanceExamples.margin;
import static software.ulpgc.architecture.domain.AttendanceExamples.out;

class LateExitRuleTest {
    private final IncidentRule rule = new LateExitRule(margin);

    @Test
    void elevenMinutesAfterIsAnIncidentButTenAreNot() {
        assertThat(rule.appliesTo(attendance(in("08:00"), out("15:10")))).isFalse();
        assertThat(rule.appliesTo(attendance(in("08:00"), out("15:11")))).isTrue();
        assertThat(rule.type()).isEqualTo(IncidentType.LATE_EXIT);
    }

    @Test
    void anAutomaticExitIsNotALateExit() {
        assertThat(rule.appliesTo(attendance(in("08:00"), automaticOut("16:00")))).isFalse();
    }

    @Test
    void withoutAnExitItIsNotLate() {
        assertThat(rule.appliesTo(attendance(in("08:00")))).isFalse();
    }
}
