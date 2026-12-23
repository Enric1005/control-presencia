package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Center;

import java.util.List;

public interface CenterSerializer {
    String serialize(Center center);
    String serialize(List<Center> centers);
}
