public interface Tradeable {
    String getSymbol();

    double getCurrentPriceValue();

    boolean isAvailableForTrading();

    default String getTradingInfo() {
        return String.format(
            java.util.Locale.US,
            "%s @ %.2f [%s]",
            getSymbol(),
            getCurrentPriceValue(),
            isAvailableForTrading() ? "AVAILABLE" : "UNAVAILABLE"
        );
    }
}
