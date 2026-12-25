package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Team;
import software.ulpgc.presence.architecture.model.TeamRequest;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.TeamRequestDeserializer;
import software.ulpgc.presence.architecture.ports.TeamSerializer;
import software.ulpgc.presence.architecture.ports.TeamStore;

import java.util.Optional;

public class CreateTeamOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede crear equipos";
    public static final String missingReason = "Escribe el nombre del equipo";
    public static final String nameReason = "Escribe un nombre de 100 caracteres como máximo";
    private final TeamRequestDeserializer deserializer;
    private final TeamStore teams;
    private final IdGenerator idGenerator;
    private final TeamSerializer serializer;

    public CreateTeamOperation(TeamRequestDeserializer deserializer, TeamStore teams, IdGenerator idGenerator, TeamSerializer serializer) {
        this.deserializer = deserializer;
        this.teams = teams;
        this.idGenerator = idGenerator;
        this.serializer = serializer;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<TeamRequest> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        if (!request.get().hasValidName()) return Output.badRequest(nameReason);
        return create(request.get());
    }

    private Output create(TeamRequest request) {
        Team team = new Team(idGenerator.generate(), request.name());
        teams.add(team);
        return Output.created(serializer.serialize(team));
    }
}
