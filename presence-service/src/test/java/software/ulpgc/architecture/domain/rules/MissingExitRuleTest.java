package software.ulpgc.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.rules.IncidentRule;
import software.ulpgc.presence.architecture.domain.rules.MissingExitRule;
import software.ulpgc.presence.architecture.model.IncidentType;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.AttendanceExamples.attendance;
import static software.ulpgc.architecture.domain.AttendanceExamples.automaticOut;
import static software.ulpgc.architecture.domain.AttendanceExamples.in;
import static software.ulpgc.architecture.domain.AttendanceExamples.out;

class MissingExitRuleTest {
    private final IncidentRule rule = new MissingExitRule();

    @Test
    void anAutomaticExitMeansThatTheEmployeeDidNotPunchIt() {
        assertThat(rule.appliesTo(attendance(in("08:00"), automaticOut("16:00")))).isTrue();
        assertThat(rule.type()).isEqualTo(IncidentType.MISSING_EXIT);
    }

    @Test
    void anExitOfTheEmployeeOrAnOpenEntryIsNot() {
        assertThat(rule.appliesTo(attendance(in("08:00"), out("16:00")))).isFalse();
        assertThat(rule.appliesTo(attendance(in("08:00")))).isFalse();
        assertThat(rule.appliesTo(attendance())).isFalse();
    }
}
