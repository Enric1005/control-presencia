package software.ulpgc.presence.infrastructure.adapters;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import software.ulpgc.presence.architecture.model.TimeSlot;
import software.ulpgc.presence.architecture.model.schedule.ContinuousSchedule;
import software.ulpgc.presence.architecture.model.schedule.RotatingSchedule;
import software.ulpgc.presence.architecture.model.schedule.Schedule;
import software.ulpgc.presence.architecture.model.schedule.ShiftDay;
import software.ulpgc.presence.architecture.model.schedule.SplitSchedule;
import software.ulpgc.presence.architecture.ports.ScheduleDeserializer;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class JsonScheduleDeserializer implements ScheduleDeserializer {

    @Override
    public Optional<Schedule> deserialize(String data) {
        try {
            return Optional.of(scheduleIn(JsonParser.parseString(data).getAsJsonObject()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private Schedule scheduleIn(JsonObject json) {
        boolean worksOnHolidays = json.get("worksOnHolidays").getAsBoolean();
        return switch (json.get("type").getAsString()) {
            case "CONTINUOUS" -> new ContinuousSchedule(workingDaysIn(json), slotIn(json.get("slot")), worksOnHolidays);
            case "SPLIT" -> new SplitSchedule(workingDaysIn(json), slotsIn(json.getAsJsonArray("slots")), worksOnHolidays);
            case "ROTATING" -> new RotatingSchedule(cycleIn(json.getAsJsonArray("cycle")), worksOnHolidays);
            default -> throw new IllegalArgumentException("Unknown schedule type");
        };
    }

    private Set<DayOfWeek> workingDaysIn(JsonObject json) {
        Set<DayOfWeek> days = new HashSet<>();
        for (JsonElement day : json.getAsJsonArray("workingDays")) {
            days.add(DayOfWeek.valueOf(day.getAsString()));
        }
        if (days.isEmpty()) throw new IllegalArgumentException("A schedule needs at least one working day");
        return days;
    }

    private List<TimeSlot> slotsIn(JsonArray json) {
        List<TimeSlot> slots = new ArrayList<>();
        for (JsonElement slot : json) {
            slots.add(slotIn(slot));
        }
        return slots;
    }

    private List<ShiftDay> cycleIn(JsonArray json) {
        List<ShiftDay> cycle = new ArrayList<>();
        for (JsonElement day : json) {
            cycle.add(day.isJsonNull() ? ShiftDay.free() : ShiftDay.working(slotIn(day)));
        }
        return cycle;
    }

    private TimeSlot slotIn(JsonElement json) {
        return new TimeSlot(timeIn(json, "start"), timeIn(json, "end"));
    }

    private LocalTime timeIn(JsonElement slot, String field) {
        return LocalTime.parse(slot.getAsJsonObject().get(field).getAsString());
    }
}
