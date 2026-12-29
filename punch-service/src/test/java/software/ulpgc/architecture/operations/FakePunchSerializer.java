package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.ports.PunchSerializer;

import java.util.List;

public class FakePunchSerializer implements PunchSerializer {

    @Override
    public String serialize(Punch punch) {
        return punch.type() + " " + punch.employeeId();
    }

    @Override
    public String serialize(List<Punch> punches) {
        return String.join(",", punches.stream().map(Punch::id).toList());
    }
}
