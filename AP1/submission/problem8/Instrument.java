import java.time.LocalDateTime;

public abstract class Instrument implements Priceable, Tradeable {
    private final String symbol;
    private String name;
    private double currentPrice;
    private LocalDateTime lastUpdated;

    public Instrument(String symbol, String name, double currentPrice) {
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = currentPrice;
        this.lastUpdated = LocalDateTime.now();
    }

    public abstract double riskScore();

    public abstract String assetClass();

    public abstract void accept(InstrumentVisitor visitor);
    
    public void updatePrice(double newPrice) {
        if (newPrice < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.currentPrice = newPrice;
        this.lastUpdated = LocalDateTime.now();
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getCurrentPriceValue() {
        return currentPrice;
    }

    @Override
    public double getPriceChange(double previousPrice) {
        return getCurrentPriceValue() - previousPrice;
    }

    @Override
    public double getPriceChangePercent(double previousPrice) {
        return (getCurrentPriceValue() - previousPrice) / previousPrice * 100.0;
    }

    @Override
    public boolean isAvailableForTrading() {
        return getCurrentPriceValue() > 0;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    @Override
    public String toString() {
        return String.format(
            java.util.Locale.US,
            "%s[symbol=%s, price=%.2f, risk=%.2f]",
            getClass().getSimpleName(),
            symbol,
            currentPrice,
            riskScore()
        );
    }
}
