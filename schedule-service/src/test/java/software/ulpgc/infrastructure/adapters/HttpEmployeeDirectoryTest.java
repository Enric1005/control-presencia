package software.ulpgc.infrastructure.adapters;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.assignment.Employee;
import software.ulpgc.presence.architecture.model.assignment.TeamMembership;
import software.ulpgc.presence.architecture.ports.EmployeeDirectory;
import software.ulpgc.presence.infrastructure.adapters.HttpEmployeeDirectory;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HttpEmployeeDirectoryTest {
    private static final LocalDate march = LocalDate.of(2027, 3, 1);
    private static final String ana = "{\"id\":\"ana\",\"name\":\"Ana\",\"centerId\":\"office\",\"active\":true}";

    @Test
    void findsAnEmployee() throws IOException {
        try (FakeService found = FakeService.answering(200, ana); FakeService missing = FakeService.answering(404, "")) {
            assertThat(directoryOf(found).find("ana")).contains(new Employee("ana", "office", true));
            assertThat(found.requests()).containsExactly("GET /employees/ana ");
            assertThat(directoryOf(missing).find("ana")).isEmpty();
        }
    }

    @Test
    void anIdThatCannotBeAnEmployeeIsNotEvenAsked() throws IOException {
        try (FakeService service = FakeService.answering(200, ana)) {
            assertThat(directoryOf(service).find("../health")).isEmpty();
            assertThat(service.requests()).isEmpty();
        }
    }

    @Test
    void findsAllTheEmployees() throws IOException {
        try (FakeService service = FakeService.answering(200, "[" + ana + "," + ana.replace("true", "false") + "]")) {
            assertThat(directoryOf(service).findAll()).containsExactly(new Employee("ana", "office", true), new Employee("ana", "office", false));
        }
    }

    @Test
    void findsATeamAmongAll() throws IOException {
        try (FakeService service = FakeService.answering(200, "[{\"id\":\"kitchen\"},{\"id\":\"bar\"}]")) {
            assertThat(directoryOf(service).hasTeam("bar")).isTrue();
            assertThat(directoryOf(service).hasTeam("office")).isFalse();
        }
    }

    @Test
    void groupsTheTeamsByEmployee() throws IOException {
        String json = """
                [{"employeeId":"ana","teamId":"kitchen","from":"2027-03-01","to":"2027-03-14"},
                 {"employeeId":"ana","teamId":"bar","from":"2027-03-15"},
                 {"employeeId":"luis","teamId":"bar","from":"2027-03-01"}]""";
        try (FakeService service = FakeService.answering(200, json)) {
            assertThat(directoryOf(service).membershipsBetween(march, march.plusDays(30))).isEqualTo(Map.of(
                    "ana", List.of(new TeamMembership("kitchen", march, Optional.of(march.plusDays(13))),
                            new TeamMembership("bar", march.plusDays(14), Optional.empty())),
                    "luis", List.of(new TeamMembership("bar", march, Optional.empty()))));
            assertThat(service.requests()).containsExactly("GET /team-memberships?from=2027-03-01&to=2027-03-31 ");
        }
    }

    @Test
    void anyOtherAnswerOrNoneIsAFailure() throws IOException {
        FakeService service = FakeService.answering(503, "");
        assertFails(service);
        service.close();
        assertFails(service);
    }

    private static void assertFails(FakeService service) {
        assertThatThrownBy(() -> directoryOf(service).find("ana")).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> directoryOf(service).hasTeam("bar")).isInstanceOf(IllegalStateException.class);
    }

    private static EmployeeDirectory directoryOf(FakeService service) {
        return new HttpEmployeeDirectory(service.url());
    }
}
