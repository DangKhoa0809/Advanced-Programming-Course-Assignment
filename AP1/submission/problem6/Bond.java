public class Bond extends Instrument {
    private final double couponRate;
    private final int maturityYears;

    public Bond(String symbol, String name, double currentPrice, double couponRate, int maturityYears) {
        super(symbol, name, currentPrice);
        this.couponRate = couponRate;
        this.maturityYears = maturityYears;
    }

    @Override
    public double riskScore() {
        return maturityYears > 10 ? 4.0 : 2.0;
    }

    @Override
    public String assetClass() {
        return "FIXED_INCOME";
    }

    @Override
    public void accept(InstrumentVisitor visitor) {
        visitor.visit(this);
    }

    public double annualCouponPayment(int units) {
        return units * getCurrentPriceValue() * couponRate / 100.0;
    }

    public double getCouponRate() {
        return couponRate;
    }

    public int getMaturityYears() {
        return maturityYears;
    }
}
