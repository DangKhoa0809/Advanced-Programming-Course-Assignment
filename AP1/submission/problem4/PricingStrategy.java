public interface PricingStrategy {
    double calculateFairValue(Instrument instrument);

    default String strategyName() {
        return getClass().getSimpleName();
    }
}
