package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.ports.CenterSerializer;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class RetrieveCenterOperation implements Operation {
    public static final String notFoundReason = "El centro no existe";
    private final CenterStore centers;
    private final CenterSerializer serializer;

    public RetrieveCenterOperation(CenterStore centers, CenterSerializer serializer) {
        this.centers = centers;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        Optional<Center> center = centers.find(input.pathParam("id"));
        if (center.isEmpty()) return Output.notFound(notFoundReason);
        return Output.ok(serializer.serialize(center.get()));
    }
}
