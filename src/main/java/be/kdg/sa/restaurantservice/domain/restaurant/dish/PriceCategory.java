package be.kdg.sa.restaurantservice.domain.restaurant.dish;

public enum PriceCategory {
    BUDGET("€", "< €10"),
    MID_RANGE("€€", "€11 - €30"),
    HIGH_END("€€€", "€31 - €60"),
    PREMIUM("€€€€", "> €60");

    private final String symbol;
    private final String description;

    PriceCategory(String symbol, String description) {
        this.symbol = symbol;
        this.description = description;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getDescription() {
        return description;
    }
}
