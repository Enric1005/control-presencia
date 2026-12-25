package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.Employee;
import software.ulpgc.presence.architecture.model.TeamChange;
import software.ulpgc.presence.architecture.model.TeamMembership;
import software.ulpgc.presence.architecture.operations.support.Caller;
import software.ulpgc.presence.architecture.ports.CenterDirectory;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.EmployeeStore;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.TeamChangeDeserializer;
import software.ulpgc.presence.architecture.ports.TeamMembershipStore;
import software.ulpgc.presence.architecture.ports.TeamStore;

import java.time.LocalDate;
import java.util.Optional;

public class ChangeTeamOperation implements Operation {
    public static final String managerReason = "Solo un responsable puede cambiar equipos";
    public static final String notFoundReason = "Ese empleado no existe";
    public static final String missingReason = "Revisa el equipo y la fecha del cambio";
    public static final String teamReason = "El equipo no existe";
    public static final String pastReason = "El cambio tiene que ser de hoy en adelante";
    public static final String laterChangeReason = "Ya hay un cambio de equipo en esa fecha o más adelante";
    private final TeamChangeDeserializer deserializer;
    private final EmployeeStore employees;
    private final Clock clock;
    private final CenterDirectory centers;
    private final TeamMembershipStore memberships;
    private final TeamStore teams;
    private final IdGenerator idGenerator;

    public ChangeTeamOperation(TeamChangeDeserializer deserializer, EmployeeStore employees, Clock clock, CenterDirectory centers,
                               TeamMembershipStore memberships, TeamStore teams, IdGenerator idGenerator) {
        this.deserializer = deserializer;
        this.employees = employees;
        this.clock = clock;
        this.centers = centers;
        this.memberships = memberships;
        this.teams = teams;
        this.idGenerator = idGenerator;
    }

    @Override
    public Output execute(Input input) {
        if (!Caller.of(input).isManager()) return Output.forbidden(managerReason);
        Optional<TeamChange> request = deserializer.deserialize(input.body());
        if (request.isEmpty()) return Output.badRequest(missingReason);
        Optional<Employee> employee = employees.find(input.pathParam("id"));
        if (employee.isEmpty()) return Output.notFound(notFoundReason);
        Optional<TeamMembership> last = memberships.findLast(employee.get().id());
        LocalDate from = request.get().from();
        if (asksForAnUnknownTeam(request.get())) return Output.badRequest(teamReason);
        if (last.isPresent() && from.isBefore(today(employee.get()))) return Output.badRequest(pastReason);
        if (last.isPresent() && !last.get().from().isBefore(from)) return Output.conflict(laterChangeReason);
        return change(employee.get(), request.get(), last);
    }

    private boolean asksForAnUnknownTeam(TeamChange request) {
        return request.teamId().isPresent() && teams.find(request.teamId().get()).isEmpty();
    }

    private LocalDate today(Employee employee) {
        return clock.now().atZone(centers.zoneOf(employee.centerId())).toLocalDate();
    }

    private Output change(Employee employee, TeamChange request, Optional<TeamMembership> last) {
        if (last.isPresent() && last.get().reaches(request.from())) memberships.save(last.get().endingOn(request.from().minusDays(1)));
        if (request.teamId().isPresent()) memberships.save(newMembership(employee, request));
        return Output.noContent();
    }

    private TeamMembership newMembership(Employee employee, TeamChange request) {
        return new TeamMembership(idGenerator.generate(), employee.id(), request.teamId().get(), request.from(), Optional.empty());
    }
}
