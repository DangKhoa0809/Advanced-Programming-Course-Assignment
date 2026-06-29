public class TaxReportVisitor implements InstrumentVisitor {
    private double totalTaxLiability;
    private final StringBuilder report = new StringBuilder();

    @Override
    public void visit(Stock stock) {
        double tax = stock.getCurrentPriceValue() * 0.15;
        totalTaxLiability += tax;
        appendTaxLine("Stock", stock.getSymbol(), tax);
    }

    @Override
    public void visit(Bond bond) {
        double tax = bond.annualCouponPayment(1) * 0.30;
        totalTaxLiability += tax;
        appendTaxLine("Bond", bond.getSymbol(), tax);
    }

    @Override
    public void visit(Option option) {
        double tax = option.getCurrentPriceValue() * 0.20;
        totalTaxLiability += tax;
        appendTaxLine("Option", option.getSymbol(), tax);
    }

    @Override
    public void visit(Future future) {
        double tax = future.getCurrentPriceValue() * 0.20;
        totalTaxLiability += tax;
        appendTaxLine("Future", future.getSymbol(), tax);
    }

    public double getTotalTaxLiability() {
        return totalTaxLiability;
    }

    public String getReport() {
        return report.toString()
            + String.format(java.util.Locale.US, "Total Tax: %.2f", totalTaxLiability);
    }

    private void appendTaxLine(String instrumentType, String symbol, double tax) {
        report.append(
            String.format(java.util.Locale.US, "%s %s: %.2f%n", instrumentType, symbol, tax)
        );
    }
}
