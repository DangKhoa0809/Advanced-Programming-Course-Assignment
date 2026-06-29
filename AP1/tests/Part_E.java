
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class Part_E {

    @Test
    void test401() {
        Stock stock = new Stock("AAPL", "Apple", 100.0, 2_000_000_000.0, "TECH");
        Bond bond = new Bond("B1", "Bond", 1000.0, 5.0, 5); // coupon = 50
        Option option = new Option("OPT1", "Option", 200.0, 180.0, true, 30);
        Future future = new Future("FUT1", "Future", 300.0, 10.0, 60);

        TaxReportVisitor visitor = new TaxReportVisitor();

        // ===== accept visitor =====
        stock.accept(visitor);
        bond.accept(visitor);
        option.accept(visitor);
        future.accept(visitor);

        // ===== Expected tax =====
        // Stock: 15% * 100 = 15
        // Bond: 30% * (5% * 1000) = 30% * 50 = 15
        // Option: 20% * 200 = 40
        // Future: 20% * 300 = 60
        double expectedTotal = 15 + 15 + 40 + 60;

        // ===== total tax =====
        assertEquals(expectedTotal, visitor.getTotalTaxLiability(), 0.001);

        // ===== report =====
        String report = visitor.getReport();
        String expected =
            "Stock AAPL: 15.00\n" +
            "Bond B1: 15.00\n" +
            "Option OPT1: 40.00\n" +
            "Future FUT1: 60.00\n" +
            "Total Tax: 130.00";

        assertEquals(expected, report.trim());

    }
 
}
