
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

public class Part_C {

    @Test
    void test201() {
        Stock stock = new Stock("AAPL", "Apple", 160.0, 2_000_000_000.0, "TECH");
        Position pos = new Position(stock, 10, 150.0);
        assertEquals(1600.0, pos.marketValue(), 0.001);
        assertEquals(100.0, pos.unrealizedPnL(), 0.001);
        pos.addQuantity(10, 170.0);
        assertEquals(20, pos.getQuantity());
        assertEquals(160.0, pos.getAverageCostBasis(), 0.001);
        assertEquals(3200.0, pos.marketValue(), 0.001);
        assertEquals(0.0, pos.unrealizedPnL(), 0.001);
        String s = pos.toString();
        assertEquals("Position[symbol=AAPL, qty=20, value=3200.00, pnl=0.00]", s);
    }

    @Test
    void test202() throws Exception {
        Portfolio pf = new Portfolio("P1", "VoTien");

        Stock aapl = new Stock("AAPL", "Apple", 100.0, 2_000_000_000.0, "TECH");
        Bond bond = new Bond("B1", "Gov Bond", 1000.0, 5.0, 5);

        // Observer để test notify
        List<String> events = new ArrayList<>();
        pf.addObserver(events::add);

        // ===== addPosition =====
        pf.addPosition(aapl, 10, 90.0);   // value = 1000
        pf.addPosition(bond, 2, 950.0);   // value = 2000

        assertEquals(2, pf.getPositionsSortedByValue().size());

        // ===== getPosition =====
        Position p1 = pf.getPosition("AAPL");
        assertEquals(10, p1.getQuantity());

        // ===== totalMarketValue =====
        assertEquals(3000.0, pf.totalMarketValue(), 0.001);

        // ===== totalUnrealizedPnL =====
        // AAPL: (100-90)*10 = 100
        // BOND: (1000-950)*2 = 100
        assertEquals(200.0, pf.totalUnrealizedPnL(), 0.001);

        // ===== getPositionsSortedByValue =====
        List<Position> sorted = pf.getPositionsSortedByValue();
        assertEquals("B1", sorted.get(0).getInstrument().getSymbol());

        // ===== allocationByAssetClass =====
        Map<String, Double> alloc = pf.allocationByAssetClass();
        assertTrue(alloc.containsKey("EQUITY"));
        assertTrue(alloc.containsKey("FIXED_INCOME"));

        // tổng ~100%
        double totalPercent = 0;
        for (double v : alloc.values()) totalPercent += v;
        assertEquals(100.0, totalPercent, 0.001);

        // ===== revalueAll =====
        PricingStrategy strategy = new SimplePricingStrategy();
        pf.revalueAll(strategy);

        // giá AAPL: 100 → 105
        assertEquals(105.0, aapl.getCurrentPriceValue(), 0.001);

        // ===== removePosition =====
        pf.removePosition("AAPL");
        assertThrows(PositionNotFoundException.class, () -> pf.getPosition("AAPL"));

        // ===== Observer check =====
        assertTrue(events.contains("ADDED: AAPL x10"));
        assertTrue(events.contains("ADDED: B1 x2"));
        assertTrue(events.contains("REVALUED: SimplePricingStrategy"));
        assertTrue(events.contains("REMOVED: AAPL"));

        // ===== Getter =====
        assertEquals("P1", pf.getPortfolioId());
        assertEquals("VoTien", pf.getOwnerName());
    }

    @Test
    void test203() {
        Portfolio pf = new Portfolio("P2", "Tester");

        PositionNotFoundException getEx =
            assertThrows(PositionNotFoundException.class, () -> pf.getPosition("MSFT"));
        assertEquals("Position not found: MSFT", getEx.getMessage());

        PositionNotFoundException removeEx =
            assertThrows(PositionNotFoundException.class, () -> pf.removePosition("MSFT"));
        assertEquals("Position not found: MSFT", removeEx.getMessage());
    }

    @Test
    void test235() {
        Portfolio pf = new Portfolio("P01", "VOTIEN");

        List<String> callOrder = new ArrayList<>();

        Observer<String> obs1 = event -> callOrder.add("obs1");
        Observer<String> obs2 = event -> callOrder.add("obs2");
        Observer<String> obs3 = event -> callOrder.add("obs3");

        pf.addObserver(obs1);
        pf.addObserver(obs2);
        pf.addObserver(obs3);

        pf.addObserver(obs1);

        pf.notifyObservers("abc");

        assertEquals(3, callOrder.size());
        assertEquals("obs2", callOrder.get(0));
        assertEquals("obs3", callOrder.get(1));
        assertEquals("obs1", callOrder.get(2));
    }
}
