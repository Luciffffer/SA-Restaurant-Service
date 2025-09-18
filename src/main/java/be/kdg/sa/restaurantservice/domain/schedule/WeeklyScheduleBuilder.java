package be.kdg.sa.restaurantservice.domain.schedule;

import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class WeeklyScheduleBuilder {

    private final Map<DayOfWeek, DailySchedule> days = new EnumMap<>(DayOfWeek.class);
    private DayOfWeek currentDay;
    private List<OpeningInterval> currentIntervals;

    public static WeeklyScheduleBuilder start() {
        return new WeeklyScheduleBuilder();
    }

    public WeeklyScheduleBuilder day(DayOfWeek day) {
        if (currentDay != null) {
            days.put(currentDay, new DailySchedule(currentDay, currentIntervals));
        }
        currentDay = day;
        currentIntervals = new java.util.ArrayList<>();
        return this;
    }

    public WeeklyScheduleBuilder open(int openHour, int openMinute, int closeHour, int closeMinute) {
        currentIntervals.add(new OpeningInterval(
                java.time.LocalTime.of(openHour, openMinute),
                java.time.LocalTime.of(closeHour, closeMinute)
        ));
        return this;
    }

    public WeeklyScheduleBuilder closed() {
        currentIntervals.clear();
        return this;
    }

    public WeeklySchedule build() {
        if (currentDay != null) {
            days.put(currentDay, new DailySchedule(currentDay, currentIntervals));
        }
        return new WeeklySchedule(days);
    }

}
