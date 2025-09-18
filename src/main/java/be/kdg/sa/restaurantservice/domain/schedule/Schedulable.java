package be.kdg.sa.restaurantservice.domain.schedule;

import java.time.DayOfWeek;
import java.time.LocalTime;

public interface Schedulable {
    boolean isOpenAt(DayOfWeek day, LocalTime interval);
}
