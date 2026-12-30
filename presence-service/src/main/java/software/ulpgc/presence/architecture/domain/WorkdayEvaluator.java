package software.ulpgc.presence.architecture.domain;

import software.ulpgc.presence.architecture.domain.rules.IncidentRule;
import software.ulpgc.presence.architecture.model.DayResult;
import software.ulpgc.presence.architecture.model.DetectedIncident;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.Workday;
import software.ulpgc.presence.architecture.model.WorkdaySlot;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class WorkdayEvaluator {
    private final List<IncidentRule> rules;

    public WorkdayEvaluator(List<IncidentRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public DayResult evaluate(Workday workday, List<Punch> punches, List<DetectedIncident> accepted, Instant now) {
        List<SlotAttendance> attendances = attendancesOf(workday, punches, now);
        return new DayResult(workday.date(), expectedIn(workday), countedIn(attendances, accepted),
                earlyEntryMinutesIn(attendances), incidentsIn(attendances));
    }

    private List<SlotAttendance> attendancesOf(Workday workday, List<Punch> punches, Instant now) {
        return workday.slots().stream().map(slot -> new SlotAttendance(slot, punchesOf(slot, punches), now)).toList();
    }

    private List<Punch> punchesOf(WorkdaySlot slot, List<Punch> punches) {
        return punches.stream().filter(punch -> punch.slotStart().equals(slot.startsAt())).toList();
    }

    private Duration expectedIn(Workday workday) {
        Duration expected = Duration.ZERO;
        for (WorkdaySlot slot : workday.slots()) {
            expected = expected.plus(Duration.between(slot.startsAt(), slot.endsAt()));
        }
        return expected;
    }

    private Duration countedIn(List<SlotAttendance> attendances, List<DetectedIncident> accepted) {
        Duration counted = Duration.ZERO;
        for (SlotAttendance attendance : attendances) {
            counted = counted.plus(attendance.workedUntil(limitOf(attendance, accepted)));
        }
        return counted;
    }

    private Instant limitOf(SlotAttendance attendance, List<DetectedIncident> accepted) {
        Instant slotEnd = attendance.slot().endsAt();
        if (!hasAcceptedExit(attendance.slot(), accepted)) return slotEnd;
        return attendance.lastExit().map(Punch::at).orElse(slotEnd);
    }

    private boolean hasAcceptedExit(WorkdaySlot slot, List<DetectedIncident> accepted) {
        return accepted.contains(new DetectedIncident(slot.startsAt(), IncidentType.LATE_EXIT))
                || accepted.contains(new DetectedIncident(slot.startsAt(), IncidentType.MISSING_EXIT));
    }

    private long earlyEntryMinutesIn(List<SlotAttendance> attendances) {
        return attendances.stream().mapToLong(SlotAttendance::earlyEntryMinutes).sum();
    }

    private List<DetectedIncident> incidentsIn(List<SlotAttendance> attendances) {
        List<DetectedIncident> incidents = new ArrayList<>();
        for (SlotAttendance attendance : attendances) {
            incidents.addAll(incidentsOf(attendance));
        }
        return incidents;
    }

    private List<DetectedIncident> incidentsOf(SlotAttendance attendance) {
        return rules.stream()
                .filter(rule -> rule.appliesTo(attendance))
                .map(rule -> new DetectedIncident(attendance.slot().startsAt(), rule.type()))
                .toList();
    }
}
