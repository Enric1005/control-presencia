package software.ulpgc.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.rules.IncidentRule;
import software.ulpgc.presence.architecture.domain.rules.EarlyExitRule;
import software.ulpgc.presence.architecture.model.IncidentType;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.AttendanceExamples.attendance;
import static software.ulpgc.architecture.domain.AttendanceExamples.attendanceAt;
import static software.ulpgc.architecture.domain.AttendanceExamples.in;
import static software.ulpgc.architecture.domain.AttendanceExamples.margin;
import static software.ulpgc.architecture.domain.AttendanceExamples.out;

class EarlyExitRuleTest {
    private final IncidentRule rule = new EarlyExitRule(margin);

    @Test
    void elevenMinutesEarlyIsAnIncidentButTenAreNot() {
        assertThat(rule.appliesTo(attendance(in("08:00"), out("14:50")))).isFalse();
        assertThat(rule.appliesTo(attendance(in("08:00"), out("14:49")))).isTrue();
        assertThat(rule.type()).isEqualTo(IncidentType.EARLY_EXIT);
    }

    @Test
    void waitsUntilTheSlotEndsBecauseTheEmployeeMayComeBack() {
        assertThat(rule.appliesTo(attendanceAt("14:59", in("08:00"), out("11:00")))).isFalse();
        assertThat(rule.appliesTo(attendanceAt("15:00", in("08:00"), out("11:00")))).isTrue();
    }

    @Test
    void withoutAnExitItIsNotEarly() {
        assertThat(rule.appliesTo(attendance(in("08:00")))).isFalse();
        assertThat(rule.appliesTo(attendance())).isFalse();
    }
}
