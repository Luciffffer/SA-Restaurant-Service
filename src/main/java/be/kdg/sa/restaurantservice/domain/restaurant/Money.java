package be.kdg.sa.restaurantservice.domain.restaurant;

import java.math.BigDecimal;

public record Money(BigDecimal amount) {

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money {
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount must be non-negative");
        }
    }

    public Money add(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money subtract(Money other) {
        BigDecimal result = amount.subtract(other.amount);
        if (result.signum() < 0) {
            throw new IllegalArgumentException("Resulting amount cannot be negative");
        }
        return new Money(result);
    }

    public Money multiply(BigDecimal factor) {
        if (factor.signum() < 0) {
            throw new IllegalArgumentException("Factor must be non-negative");
        }
        return new Money(amount.multiply(factor));
    }

}
