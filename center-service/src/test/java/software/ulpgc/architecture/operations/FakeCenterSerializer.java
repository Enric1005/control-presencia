package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.ports.CenterSerializer;

import java.util.List;

public class FakeCenterSerializer implements CenterSerializer {

    @Override
    public String serialize(Center center) {
        return center.id();
    }

    @Override
    public String serialize(List<Center> centers) {
        return String.join(",", centers.stream().map(Center::id).toList());
    }
}
