package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Center;
import software.ulpgc.presence.architecture.model.CenterRequest;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.CenterRequestDeserializer;
import software.ulpgc.presence.architecture.ports.CenterSerializer;
import software.ulpgc.presence.architecture.ports.CenterStore;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;

import java.util.Optional;

public class CreateCenterOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede crear centros";
    public static final String missingReason = "Revisa el nombre, la zona horaria y la hora de cierre";
    public static final String nameReason = "Escribe un nombre de 100 caracteres como máximo";
    private final CenterRequestDeserializer deserializer;
    private final CenterStore centers;
    private final IdGenerator idGenerator;
    private final CenterSerializer serializer;

    public CreateCenterOperation(CenterRequestDeserializer deserializer, CenterStore centers, IdGenerator idGenerator, CenterSerializer serializer) {
        this.deserializer = deserializer;
        this.centers = centers;
        this.idGenerator = idGenerator;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<CenterRequest> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        if (!request.get().hasValidName()) return Output.badRequest(nameReason);
        return create(request.get());
    }

    private Output create(CenterRequest request) {
        Center center = new Center(idGenerator.generate(), request.name(), request.timeZone(), request.closingTime());
        centers.add(center);
        return Output.created(serializer.serialize(center));
    }
}
