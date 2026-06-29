
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

public class Part_D {

    @Test
    void test301() {
        RiskAnalyzer<Instrument> analyzer = new RiskAnalyzer<>();

        Stock s1 = new Stock("AAPL", "Apple", 100, 2_000_000_000.0, "TECH"); // risk ~5.0
        Stock s2 = new Stock("SMALL", "SmallCap", 50, 500_000_000.0, "TECH"); // risk ~7.5
        Bond b1 = new Bond("B1", "Bond", 1000, 5.0, 15); // risk 4.0

        analyzer.add(s1);
        analyzer.add(s2);
        analyzer.add(b1);

        // ===== averageRisk =====
        double avg = analyzer.averageRisk();
        assertEquals((5.0 + 7.5 + 4.0) / 3, avg, 0.001);

        // ===== highestRisk =====
        Instrument high = analyzer.highestRisk();
        assertEquals("SMALL", high.getSymbol());

        // ===== lowestRisk =====
        Instrument low = analyzer.lowestRisk();
        assertEquals("B1", low.getSymbol());

        // ===== getAboveRiskThreshold =====
        List<Instrument> list = analyzer.getAboveRiskThreshold(6.0);

        assertEquals(1, list.size());
        assertEquals("SMALL", list.get(0).getSymbol());
    }

    @Test
    void test302() {
        RiskAnalyzer<Instrument> analyzer = new RiskAnalyzer<>();

        Stock original = new Stock("AAPL", "Apple", 100.0, 2_000_000_000.0, "TECH"); // risk 5.0
        Bond bond = new Bond("B1", "Bond", 1000.0, 5.0, 5); // risk 2.0
        Stock replacement = new Stock("AAPL", "Apple Updated", 120.0, 500_000_000.0, "TECH"); // risk 7.5

        analyzer.add(original);
        analyzer.add(bond);
        analyzer.add(replacement);

        assertEquals((7.5 + 2.0) / 2, analyzer.averageRisk(), 0.001);
        assertEquals("AAPL", analyzer.highestRisk().getSymbol());
        assertEquals("B1", analyzer.lowestRisk().getSymbol());

        List<Instrument> list = analyzer.getAboveRiskThreshold(6.0);
        assertEquals(1, list.size());
        assertSame(replacement, list.get(0));
    }

    @Test
    void test303() {
        RiskAnalyzer<Instrument> analyzer = new RiskAnalyzer<>();

        NoSuchElementException highestEx =
            assertThrows(NoSuchElementException.class, analyzer::highestRisk);
        assertEquals("No instruments.", highestEx.getMessage());

        NoSuchElementException lowestEx =
            assertThrows(NoSuchElementException.class, analyzer::lowestRisk);
        assertEquals("No instruments.", lowestEx.getMessage());
    }

    @Test
    void test304() {
        RiskAnalyzer<Instrument> analyzer = new RiskAnalyzer<>();

        Stock aapl = new Stock("AAPL", "Apple", 100.0, 500_000_000.0, "TECH"); // risk 7.5
        Stock msft = new Stock("MSFT", "Microsoft", 120.0, 700_000_000.0, "TECH"); // risk 7.5
        Bond b1 = new Bond("B1", "Bond 1", 1000.0, 5.0, 5); // risk 2.0
        Bond b2 = new Bond("B2", "Bond 2", 1000.0, 5.0, 5); // risk 2.0
        Stock aaplUpdated = new Stock("AAPL", "Apple Updated", 130.0, 800_000_000.0, "TECH"); // risk 7.5

        analyzer.add(aapl);
        analyzer.add(msft);
        analyzer.add(b1);
        analyzer.add(b2);
        analyzer.add(aaplUpdated);

        assertEquals("MSFT", analyzer.highestRisk().getSymbol());
        assertEquals("B1", analyzer.lowestRisk().getSymbol());
    }
 
}
