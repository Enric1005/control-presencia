package software.ulpgc.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.rules.IncidentRule;
import software.ulpgc.presence.architecture.domain.rules.AbsenceRule;
import software.ulpgc.presence.architecture.model.IncidentType;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.AttendanceExamples.attendance;
import static software.ulpgc.architecture.domain.AttendanceExamples.attendanceAt;
import static software.ulpgc.architecture.domain.AttendanceExamples.in;

class AbsenceRuleTest {
    private final IncidentRule rule = new AbsenceRule();

    @Test
    void itIsAnAbsenceOnlyWhenTheSlotHasEnded() {
        assertThat(rule.appliesTo(attendanceAt("14:59"))).isFalse();
        assertThat(rule.appliesTo(attendanceAt("15:00"))).isTrue();
        assertThat(rule.type()).isEqualTo(IncidentType.ABSENCE);
    }

    @Test
    void anyEntryAvoidsTheAbsence() {
        assertThat(rule.appliesTo(attendance(in("14:00")))).isFalse();
    }
}
