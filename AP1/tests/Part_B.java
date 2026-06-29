
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class Part_B {

    @Test
    void test101() {
        Instrument stock = new Stock("AAPL", "Apple", 100.0, 2_000_000_000_000.0, "Tech");
        PricingStrategy strategy = new SimplePricingStrategy();

        double fairValue = strategy.calculateFairValue(stock);

        assertEquals(105.0, fairValue);
        assertEquals("SimplePricingStrategy", strategy.strategyName());
    }


    @Test
    void test102() {
        Instrument stock = new Stock("AAPL", "Apple", 100.0, 2_000_000_000_000.0, "Tech");
        // marketCap lớn → riskScore = 3.0

        PricingStrategy strategy = new RiskAdjustedPricingStrategy();

        double fairValue = strategy.calculateFairValue(stock);

        // 100 * (1 + 0.01 * 3.0) = 103.0
        assertEquals(103.0, fairValue);
        assertEquals("RiskAdjustedPricingStrategy", strategy.strategyName());
    }

    @Test
    void test103() {
        Priceable stock = new Stock("AAPL", "Apple", 105.0, 2_000_000_000_000.0, "Tech");

        double change = stock.getPriceChange(100.0);
        double percent = stock.getPriceChangePercent(100.0);

        assertEquals(5.0, change);
        assertEquals(5.0, percent);
    }

    @Test
    void test104() {
        Tradeable stock = new Stock("AAPL", "Apple", 150.0, 2_000_000_000_000.0, "Tech");

        assertTrue(stock.isAvailableForTrading());

        String expected = "AAPL @ 150.00 [AVAILABLE]";
        assertEquals(expected, stock.getTradingInfo());
    }

    @Test
    void test118() {
        // Priceable: getPriceChange negative (price dropped)
        Priceable stock = new Stock("AAPL", "Apple", 90.0, 2_000_000_000_000.0, "Tech");

        assertEquals(-10.0, stock.getPriceChange(100.0));
    }

    @Test
    void test122() {
        // Tradeable: getTradingInfo format
        Tradeable stock = new Stock("AAPL", "Apple", 150.0, 2_000_000_000_000.0, "Tech");

        assertEquals("AAPL @ 150.00 [AVAILABLE]", stock.getTradingInfo());
    }
}
