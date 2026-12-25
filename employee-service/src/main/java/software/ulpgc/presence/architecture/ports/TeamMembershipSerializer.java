package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.TeamMembership;

import java.util.List;

public interface TeamMembershipSerializer {
    String serialize(List<TeamMembership> memberships);
}
