public class Position {
    private final Instrument instrument;
    private int quantity;
    private double averageCostBasis;

    public Position(Instrument instrument, int quantity, double averageCostBasis) {
        this.instrument = instrument;
        this.quantity = quantity;
        this.averageCostBasis = averageCostBasis;
    }

    public double marketValue() {
        return quantity * instrument.getCurrentPriceValue();
    }

    public double unrealizedPnL() {
        return marketValue() - quantity * averageCostBasis;
    }

    public void addQuantity(int qty, double costBasis) {
        int newQuantity = quantity + qty;
        if (newQuantity == 0) {
            quantity = 0;
            averageCostBasis = 0.0;
            return;
        }
        averageCostBasis =
            ((quantity * averageCostBasis) + (qty * costBasis)) / newQuantity;
        quantity = newQuantity;
    }

    public Instrument getInstrument() {
        return instrument;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAverageCostBasis() {
        return averageCostBasis;
    }

    @Override
    public String toString() {
        return String.format(
            java.util.Locale.US,
            "Position[symbol=%s, qty=%d, value=%.2f, pnl=%.2f]",
            instrument.getSymbol(),
            quantity,
            marketValue(),
            unrealizedPnL()
        );
    }
}
