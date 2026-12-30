package software.ulpgc.architecture.domain;

import software.ulpgc.presence.architecture.domain.SlotAttendance;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.model.WorkdaySlot;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class AttendanceExamples {
    public static final Duration margin = Duration.ofMinutes(10);
    public static final WorkdaySlot slot = new WorkdaySlot(at("08:00"), at("15:00"));

    private AttendanceExamples() {
    }

    public static SlotAttendance attendance(Punch... punches) {
        return attendanceAt("16:00", punches);
    }

    public static SlotAttendance attendanceAt(String now, Punch... punches) {
        return new SlotAttendance(slot, List.of(punches), at(now));
    }

    public static Punch in(String time) {
        return new Punch(slot.startsAt(), PunchType.IN, at(time), PunchOrigin.WEB);
    }

    public static Punch out(String time) {
        return new Punch(slot.startsAt(), PunchType.OUT, at(time), PunchOrigin.WEB);
    }

    public static Punch automaticOut(String time) {
        return new Punch(slot.startsAt(), PunchType.OUT, at(time), PunchOrigin.AUTOMATIC);
    }

    public static Instant at(String time) {
        return Instant.parse("2027-05-03T" + time + ":00Z");
    }
}
