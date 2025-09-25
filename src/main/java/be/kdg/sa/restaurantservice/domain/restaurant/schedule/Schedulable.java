package be.kdg.sa.restaurantservice.domain.restaurant.schedule;

import java.time.DayOfWeek;
import java.time.LocalTime;

public interface Schedulable {
    boolean isOpenAt(DayOfWeek day, LocalTime interval);
}
