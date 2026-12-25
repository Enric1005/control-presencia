package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.workday.EmployeeWorkday;
import software.ulpgc.presence.architecture.ports.WorkdaySerializer;

import java.util.List;

public class FakeWorkdaySerializer implements WorkdaySerializer {

    @Override
    public String serialize(List<EmployeeWorkday> workdays) {
        return String.join(",", workdays.stream().map(this::textOf).toList());
    }

    private String textOf(EmployeeWorkday workday) {
        return workday.employeeId() + " " + workday.workday().date() + " " + workday.workday().slots().size();
    }
}
