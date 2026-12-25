package software.ulpgc.infrastructure.adapters;

import software.ulpgc.presence.architecture.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.architecture.model.schedule.RotatingSchedule;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.ShiftDay;
import software.ulpgc.presence.architecture.model.schedule.SplitSchedule;
import software.ulpgc.presence.architecture.model.workday.TimeSlot;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

public final class ScheduleExamples {
    public static final String officeData = """
            {"type":"CONTINUOUS","worksOnHolidays":false,
             "workingDays":["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY"],
             "slot":{"start":"08:00","end":"15:00"}}""";
    public static final Schedule office = new ContinuousSchedule(
            EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), slot(8, 15), false);
    public static final String restaurantData = """
            {"type":"SPLIT","worksOnHolidays":true,
             "workingDays":["TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY"],
             "slots":[{"start":"12:00","end":"16:00"},{"start":"20:00","end":"00:00"}]}""";
    public static final Schedule restaurant = new SplitSchedule(
            EnumSet.range(DayOfWeek.TUESDAY, DayOfWeek.SUNDAY), List.of(slot(12, 16), slot(20, 0)), true);
    public static final String hospitalData = """
            {"type":"ROTATING","worksOnHolidays":true,
             "cycle":[{"start":"08:00","end":"15:00"},{"start":"15:00","end":"22:00"},{"start":"22:00","end":"08:00"},null]}""";
    public static final Schedule hospital = new RotatingSchedule(List.of(
            ShiftDay.working(slot(8, 15)), ShiftDay.working(slot(15, 22)), ShiftDay.working(slot(22, 8)), ShiftDay.free()), true);

    private ScheduleExamples() {
    }

    private static TimeSlot slot(int start, int end) {
        return new TimeSlot(LocalTime.of(start, 0), LocalTime.of(end, 0));
    }
}
