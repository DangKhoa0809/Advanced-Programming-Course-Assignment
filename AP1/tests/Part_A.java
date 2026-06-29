import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class Part_A {

    @Test
    void test001() {
        Stock s = new Stock("AAPL", "Apple", 150.0, 2_000_000_000_000.0, "Technology");

        assertEquals(3.0, s.riskScore());
        assertEquals("EQUITY", s.assetClass());
        assertEquals("Stock[symbol=AAPL, price=150.00, risk=3.00]", s.toString());
    }

    @Test
    void test002() {
        Bond b = new Bond("US10Y", "US Treasury", 1000.0, 5.0, 10);

        double payment = b.annualCouponPayment(2); // 2 bonds
        assertEquals(100.0, payment); // 2 * 1000 * 5%
    }

    @Test
    void test003() {
        Option call = new Option("AAPL-C", "Call Option", 5.0, 160.0, true, 30);

        assertTrue(call.isInTheMoney(170));  // ITM
        assertFalse(call.isInTheMoney(150)); // OTM
    }

    @Test
    void test004() {
        Future f = new Future("GOLD-F", "Gold Future", 2000.0, 100.0, 30);

        assertEquals(8.5, f.riskScore());
        assertEquals("DERIVATIVE", f.assetClass());
    }

    @Test
    void test005() {
        Stock s = new Stock("TSLA", "Tesla", 200.0, 800_000_000_000.0, "Auto");

        s.updatePrice(250.0);
        assertEquals(250.0, s.getCurrentPriceValue());

        assertThrows(IllegalArgumentException.class, () -> {
            s.updatePrice(-10.0);
        });
    }
}
