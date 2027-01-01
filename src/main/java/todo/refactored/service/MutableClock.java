package todo.refactored.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public final class MutableClock extends Clock {
    private Clock clock = Clock.systemDefaultZone();

    public MutableClock(LocalDate today) {
        if (today != null) {
            setToday(today);
        }
    }

    public void setToday(LocalDate today) {
        ZoneId zone = clock.getZone();
        clock = Clock.fixed(today.atStartOfDay(zone).toInstant(), zone);
    }

    @Override
    public ZoneId getZone() {
        return clock.getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return clock.withZone(zone);
    }

    @Override
    public Instant instant() {
        return clock.instant();
    }
}
