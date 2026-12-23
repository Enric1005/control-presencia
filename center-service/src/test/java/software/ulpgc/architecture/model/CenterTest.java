package software.ulpgc.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.presence.architecture.model.Center;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CenterTest {
    private static final Instant lateAtNight = Instant.parse("2027-05-03T22:30:00Z");
    private static final LocalDate may3 = LocalDate.of(2027, 5, 3);

    @Test
    void yesterdayIsPastButTodayAndTomorrowAreNot() {
        Center center = centerIn("Atlantic/Canary");

        assertThat(center.isPast(may3.minusDays(1), lateAtNight)).isTrue();
        assertThat(center.isPast(may3, lateAtNight)).isFalse();
        assertThat(center.isPast(may3.plusDays(1), lateAtNight)).isFalse();
    }

    @Test
    void todayDependsOnTheTimeZoneOfTheCenter() {
        assertThat(centerIn("Atlantic/Canary").isPast(may3, lateAtNight)).isFalse();
        assertThat(centerIn("Europe/Madrid").isPast(may3, lateAtNight)).isTrue();
    }

    private Center centerIn(String timeZone) {
        return new Center("office", "Oficina", ZoneId.of(timeZone), Optional.empty());
    }
}
