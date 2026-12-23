package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.ports.CenterSerializer;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.Operation;

public class ListCentersOperation implements Operation {
    private final CenterStore centers;
    private final CenterSerializer serializer;

    public ListCentersOperation(CenterStore centers, CenterSerializer serializer) {
        this.centers = centers;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        return Output.ok(serializer.serialize(centers.findAll()));
    }
}
