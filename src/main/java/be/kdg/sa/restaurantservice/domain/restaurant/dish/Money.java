package be.kdg.sa.restaurantservice.domain.restaurant.dish;

import java.math.BigDecimal;

public record Money(BigDecimal amount) {

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money {
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
    }

    public static Money add(Money first, Money second) {
        return new Money(first.amount.add(second.amount));
    }

}
