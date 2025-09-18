package be.kdg.sa.restaurantservice.domain.schedule;

import lombok.Getter;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record OpeningInterval(LocalTime open, LocalTime close) implements Schedulable {
    public OpeningInterval {
        if (open == null || close == null) throw new IllegalArgumentException("Times cannot be null");
        if (!open.isBefore(close)) throw new IllegalArgumentException("Open time must be before close time");
    }

    public boolean overlapsWith(OpeningInterval other) {
        return this.open.isBefore(other.close) && other.open.isBefore(this.close);
    }

    @Override
    public boolean isOpenAt(DayOfWeek day, LocalTime time) {
        // Leaf ignores day, just checks the time
        return open.equals(time) || (open.isBefore(time) && close.isAfter(time));
    }
}
