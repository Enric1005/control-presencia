package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.workday.EmployeeWorkday;

import java.util.List;

public interface WorkdaySerializer {
    String serialize(List<EmployeeWorkday> workdays);
}
