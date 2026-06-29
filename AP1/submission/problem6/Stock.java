public class Stock extends Instrument {
    private final double marketCap;
    private final String sector;

    public Stock(String symbol, String name, double currentPrice, double marketCap, String sector) {
        super(symbol, name, currentPrice);
        this.marketCap = marketCap;
        this.sector = sector;
    }

    @Override
    public double riskScore() {
        if (marketCap < 1_000_000_000.0) {
            return 7.5;
        }
        if (marketCap < 10_000_000_000.0) {
            return 5.0;
        }
        return 3.0;
    }

    @Override
    public String assetClass() {
        return "EQUITY";
    }

    @Override
    public void accept(InstrumentVisitor visitor) {
        visitor.visit(this);
    }
    
    public double getMarketCap() {
        return marketCap;
    }

    public String getSector() {
        return sector;
    }
}
