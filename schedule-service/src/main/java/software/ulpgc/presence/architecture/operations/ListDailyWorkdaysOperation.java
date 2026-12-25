package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.domain.EmployeeSchedule;
import software.ulpgc.presence.architecture.model.assignment.Employee;
import software.ulpgc.presence.architecture.model.workday.EmployeeWorkday;
import software.ulpgc.presence.architecture.operations.support.EmployeeScheduleReader;
import software.ulpgc.presence.architecture.operations.support.RequestedDate;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.WorkdaySerializer;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ListDailyWorkdaysOperation implements Operation {
    public static final String dateReason = "Escribe la fecha";
    private final EmployeeDirectory employees;
    private final EmployeeScheduleReader reader;
    private final WorkdaySerializer serializer;

    public ListDailyWorkdaysOperation(EmployeeDirectory employees, EmployeeScheduleReader reader, WorkdaySerializer serializer) {
        this.employees = employees;
        this.reader = reader;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<LocalDate> date = input.queryParam("date").flatMap(RequestedDate::in);
        if (date.isEmpty()) return Output.badRequest(dateReason);
        return Output.ok(serializer.serialize(workdaysOn(date.get())));
    }

    private List<EmployeeWorkday> workdaysOn(LocalDate date) {
        List<Employee> all = employees.findAll();
        Map<String, EmployeeSchedule> schedules = reader.read(all, date, date);
        List<EmployeeWorkday> workdays = new ArrayList<>();
        for (Employee employee : all) {
            EmployeeWorkday workday = new EmployeeWorkday(employee.id(), schedules.get(employee.id()).on(date));
            if (employee.active() || hasSlots(workday)) workdays.add(workday);
        }
        return workdays;
    }

    private boolean hasSlots(EmployeeWorkday workday) {
        return !workday.workday().slots().isEmpty();
    }
}
