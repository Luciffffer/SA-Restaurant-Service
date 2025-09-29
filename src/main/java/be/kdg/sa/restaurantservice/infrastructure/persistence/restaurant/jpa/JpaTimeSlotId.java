package be.kdg.sa.restaurantservice.infrastructure.persistence.restaurant.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class JpaTimeSlotId {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private LocalTime openTime;

    @Column(nullable = false)
    private UUID restaurantId;

    protected JpaTimeSlotId() {} // For JPA

    public JpaTimeSlotId(
            DayOfWeek dayOfWeek,
            LocalTime openTime,
            UUID restaurantId
    ) {
        this.dayOfWeek = dayOfWeek;
        this.openTime = openTime;
        this.restaurantId = restaurantId;
    }

    // Getters

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getOpenTime() {
        return openTime;
    }

    // Methods

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JpaTimeSlotId that)) return false;
        return Objects.equals(dayOfWeek, that.dayOfWeek) &&
                Objects.equals(openTime, that.openTime) &&
                Objects.equals(restaurantId, that.restaurantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dayOfWeek, openTime, restaurantId);
    }

}
