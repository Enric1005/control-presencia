package software.ulpgc.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.domain.WorkdayEvaluator;
import software.ulpgc.presence.architecture.domain.rules.AbsenceRule;
import software.ulpgc.presence.architecture.domain.rules.EarlyExitRule;
import software.ulpgc.presence.architecture.domain.rules.LateEntryRule;
import software.ulpgc.presence.architecture.domain.rules.LateExitRule;
import software.ulpgc.presence.architecture.domain.rules.MissingExitRule;
import software.ulpgc.presence.architecture.model.DayResult;
import software.ulpgc.presence.architecture.model.DetectedIncident;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.model.Workday;
import software.ulpgc.presence.architecture.model.WorkdaySlot;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static software.ulpgc.architecture.domain.AttendanceExamples.at;
import static software.ulpgc.architecture.domain.AttendanceExamples.automaticOut;
import static software.ulpgc.architecture.domain.AttendanceExamples.in;
import static software.ulpgc.architecture.domain.AttendanceExamples.margin;
import static software.ulpgc.architecture.domain.AttendanceExamples.out;
import static software.ulpgc.architecture.domain.AttendanceExamples.slot;

class WorkdayEvaluatorTest {
    private static final LocalDate day = LocalDate.of(2027, 5, 3);
    private static final Workday office = new Workday(day, List.of(slot));
    private static final Workday untilTwo = new Workday(day, List.of(new WorkdaySlot(at("08:00"), at("14:00"))));
    private static final WorkdaySlot lunch = new WorkdaySlot(at("12:00"), at("16:00"));
    private static final WorkdaySlot dinner = new WorkdaySlot(at("20:00"), at("23:00"));
    private static final Instant night = at("23:30");
    private final WorkdayEvaluator evaluator = new WorkdayEvaluator(List.of(
            new LateEntryRule(margin), new EarlyExitRule(margin), new LateExitRule(margin), new MissingExitRule(), new AbsenceRule()));

    @Test
    void anEarlyEntryCountsFromTheStartOfTheSlotAndIsNoted() {
        assertThat(resultOf("07:35", "15:00")).isEqualTo(dayWith(420, 25, List.of()));
    }

    @Test
    void aLateEntryCountsFromTheEntryAndIsAnIncidentAfterTenMinutes() {
        assertThat(resultOf("08:10", "15:00")).isEqualTo(dayWith(410, 0, List.of()));
        assertThat(resultOf("08:11", "15:00")).isEqualTo(dayWith(409, 0, incidentsOf(IncidentType.LATE_ENTRY)));
    }

    @Test
    void anEarlyExitCountsUntilTheExitAndIsAnIncidentAfterTenMinutes() {
        assertThat(resultOf("08:00", "14:50")).isEqualTo(dayWith(410, 0, List.of()));
        assertThat(resultOf("08:00", "14:49")).isEqualTo(dayWith(409, 0, incidentsOf(IncidentType.EARLY_EXIT)));
    }

    @Test
    void aLateExitCountsUntilTheEndOfTheSlotAndIsAnIncidentAfterTenMinutes() {
        assertThat(resultOf("08:00", "15:10")).isEqualTo(dayWith(420, 0, List.of()));
        assertThat(resultOf("08:00", "15:11")).isEqualTo(dayWith(420, 0, incidentsOf(IncidentType.LATE_EXIT)));
    }

    @Test
    void anAcceptedLateExitCountsUntilTheRealExit() {
        DayResult result = evaluate(office, List.of(in("08:00"), out("16:00")), incidentsOf(IncidentType.LATE_EXIT));

        assertThat(result.counted()).isEqualTo(Duration.ofHours(8));
        assertThat(result.incidents()).isEqualTo(incidentsOf(IncidentType.LATE_EXIT));
    }

    @Test
    void aMissingExitCountsUntilTheEndOfTheSlotAndUntilTheClosingTimeWhenAccepted() {
        List<Punch> punches = List.of(in("08:00"), automaticOut("16:00"));
        List<DetectedIncident> missingExit = incidentsOf(IncidentType.MISSING_EXIT);

        DayResult pending = evaluate(untilTwo, punches, List.of());
        DayResult accepted = evaluate(untilTwo, punches, missingExit);

        assertThat(pending.counted()).isEqualTo(Duration.ofHours(6));
        assertThat(accepted.counted()).isEqualTo(Duration.ofHours(8));
        assertThat(accepted.deviation()).isEqualTo(Duration.ofHours(2));
        assertThat(pending.incidents()).isEqualTo(missingExit);
        assertThat(accepted.incidents()).isEqualTo(missingExit);
    }

    @Test
    void acceptingALateEntryAnEarlyExitOrAnAbsenceAddsNoHours() {
        List<DetectedIncident> accepted = List.of(new DetectedIncident(slot.startsAt(), IncidentType.LATE_ENTRY),
                new DetectedIncident(slot.startsAt(), IncidentType.EARLY_EXIT), new DetectedIncident(slot.startsAt(), IncidentType.ABSENCE));

        assertThat(evaluate(office, List.of(in("09:00"), out("14:00")), accepted).counted()).isEqualTo(Duration.ofHours(5));
        assertThat(evaluate(office, List.of(), accepted).counted()).isZero();
    }

    @Test
    void anAbsenceCountsNoHours() {
        DayResult result = evaluate(office, List.of(), List.of());

        assertThat(result.incidents()).isEqualTo(incidentsOf(IncidentType.ABSENCE));
        assertThat(result.deviation()).isEqualTo(Duration.ofHours(-7));
    }

    @Test
    void aSlotCanHaveTwoIncidents() {
        assertThat(evaluate(office, List.of(in("09:00"), out("14:00")), List.of()).incidents()).containsExactly(
                new DetectedIncident(slot.startsAt(), IncidentType.LATE_ENTRY), new DetectedIncident(slot.startsAt(), IncidentType.EARLY_EXIT));
    }

    @Test
    void theBreakInsideTheSlotIsSubtractedWithoutIncidents() {
        DayResult result = evaluate(office, List.of(in("08:00"), out("11:00"), in("11:30"), out("15:00")), List.of());

        assertThat(result.counted()).isEqualTo(Duration.ofMinutes(390));
        assertThat(result.incidents()).isEmpty();
    }

    @Test
    void eachSlotOfASplitDayHasItsOwnPunchesAndIncidents() {
        List<Punch> punches = List.of(punch(lunch, PunchType.IN, "11:45"), punch(lunch, PunchType.OUT, "16:00"),
                punch(dinner, PunchType.IN, "19:50"), punch(dinner, PunchType.OUT, "23:30"));

        DayResult result = evaluate(new Workday(day, List.of(lunch, dinner)), punches,
                List.of(new DetectedIncident(lunch.startsAt(), IncidentType.LATE_EXIT)));

        assertThat(result).isEqualTo(new DayResult(day, Duration.ofHours(7), Duration.ofHours(7), 25,
                List.of(new DetectedIncident(dinner.startsAt(), IncidentType.LATE_EXIT))));
    }

    @Test
    void aNightShiftAcrossTheClockChangeCountsTheRealHours() {
        WorkdaySlot shift = new WorkdaySlot(Instant.parse("2027-03-27T22:00:00Z"), Instant.parse("2027-03-28T05:00:00Z"));
        List<Punch> punches = List.of(new Punch(shift.startsAt(), PunchType.IN, shift.startsAt(), PunchOrigin.WEB),
                new Punch(shift.startsAt(), PunchType.OUT, shift.endsAt(), PunchOrigin.WEB));

        DayResult result = evaluator.evaluate(new Workday(LocalDate.of(2027, 3, 27), List.of(shift)), punches, List.of(), shift.endsAt());

        assertThat(result.counted()).isEqualTo(Duration.ofHours(7));
        assertThat(result.deviation()).isZero();
    }

    @Test
    void nothingIsDetectedBeforeTheSlotEnds() {
        DayResult result = evaluator.evaluate(office, List.of(), List.of(), at("14:59"));

        assertThat(result.incidents()).isEmpty();
    }

    @Test
    void aFreeDayExpectsNothing() {
        assertThat(evaluate(new Workday(day, List.of()), List.of(), List.of()))
                .isEqualTo(new DayResult(day, Duration.ZERO, Duration.ZERO, 0, List.of()));
    }

    private DayResult resultOf(String entry, String exit) {
        return evaluate(office, List.of(in(entry), out(exit)), List.of());
    }

    private static DayResult dayWith(long minutes, long earlyEntryMinutes, List<DetectedIncident> incidents) {
        return new DayResult(day, Duration.ofHours(7), Duration.ofMinutes(minutes), earlyEntryMinutes, incidents);
    }

    private DayResult evaluate(Workday workday, List<Punch> punches, List<DetectedIncident> accepted) {
        return evaluator.evaluate(workday, punches, accepted, night);
    }

    private static List<DetectedIncident> incidentsOf(IncidentType type) {
        return List.of(new DetectedIncident(slot.startsAt(), type));
    }

    private static Punch punch(WorkdaySlot slot, PunchType type, String time) {
        return new Punch(slot.startsAt(), type, at(time), PunchOrigin.WEB);
    }
}
