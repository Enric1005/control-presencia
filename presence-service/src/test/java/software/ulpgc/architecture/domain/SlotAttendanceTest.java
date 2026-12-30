package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.SlotAttendance;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.AttendanceExamples.at;
import static software.ulpgc.architecture.domain.AttendanceExamples.attendance;
import static software.ulpgc.architecture.domain.AttendanceExamples.attendanceAt;
import static software.ulpgc.architecture.domain.AttendanceExamples.in;
import static software.ulpgc.architecture.domain.AttendanceExamples.out;
import static software.ulpgc.architecture.domain.AttendanceExamples.slot;

class SlotAttendanceTest {

    @Test
    void theFirstEntryAndTheLastExitAreTheOnesOfTheWholeSlot() {
        SlotAttendance attendance = attendance(in("08:00"), out("11:00"), in("11:30"), out("15:00"));

        assertThat(attendance.firstEntry()).contains(in("08:00"));
        assertThat(attendance.lastExit()).contains(out("15:00"));
    }

    @Test
    void thereIsNoLastExitWhileTheEmployeeIsInside() {
        assertThat(attendance(in("08:00"), out("11:00"), in("11:30")).lastExit()).isEmpty();
    }

    @Test
    void withoutPunchesThereIsNothing() {
        assertThat(attendance().firstEntry()).isEmpty();
        assertThat(attendance().lastExit()).isEmpty();
        assertThat(attendance().earlyEntryMinutes()).isZero();
        assertThat(attendance().workedUntil(slot.endsAt())).isZero();
    }

    @Test
    void theSlotEndsAtItsLastInstant() {
        assertThat(attendanceAt("14:59").hasEnded()).isFalse();
        assertThat(attendanceAt("15:00").hasEnded()).isTrue();
    }

    @Test
    void onlyAnEarlyEntryHasEarlyMinutes() {
        assertThat(attendance(in("07:35")).earlyEntryMinutes()).isEqualTo(25);
        assertThat(attendance(in("08:00")).earlyEntryMinutes()).isZero();
        assertThat(attendance(in("08:11")).earlyEntryMinutes()).isZero();
    }

    @Test
    void theTimeBeforeTheSlotAndAfterTheLimitDoesNotCount() {
        assertThat(attendance(in("07:35"), out("15:05")).workedUntil(at("15:00"))).isEqualTo(Duration.ofHours(7));
        assertThat(attendance(in("08:00"), out("16:00")).workedUntil(at("16:00"))).isEqualTo(Duration.ofHours(8));
        assertThat(attendance(in("08:11"), out("14:00")).workedUntil(at("15:00"))).isEqualTo(Duration.ofMinutes(349));
    }

    @Test
    void theBreakInsideTheSlotDoesNotCount() {
        assertThat(attendance(in("08:00"), out("11:00"), in("11:30"), out("15:00")).workedUntil(at("15:00")))
                .isEqualTo(Duration.ofMinutes(390));
    }

    @Test
    void anOpenEntryDoesNotCountYet() {
        assertThat(attendance(in("08:00")).workedUntil(at("15:00"))).isZero();
        assertThat(attendance(in("08:00"), out("11:00"), in("11:30")).workedUntil(at("15:00"))).isEqualTo(Duration.ofHours(3));
    }

    @Test
    void leavingBeforeTheSlotStartsCountsNothing() {
        assertThat(attendance(in("07:30"), out("07:50")).workedUntil(at("15:00"))).isZero();
    }
}
