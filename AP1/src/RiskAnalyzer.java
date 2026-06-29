import java.util.*;

public class RiskAnalyzer<T extends Instrument> {
    private final List<T> instruments = new ArrayList<>();

    public void add(T instrument) {
        Iterator<T> iterator = instruments.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getSymbol().equals(instrument.getSymbol())) {
                iterator.remove();
                break;
            }
        }
        instruments.add(instrument);
    }

    public double averageRisk() {
        if (instruments.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (T instrument : instruments) {
            total += instrument.riskScore();
        }
        return total / instruments.size();
    }

    public T highestRisk() {
        if (instruments.isEmpty()) {
            throw new NoSuchElementException("No instruments.");
        }
        T highest = instruments.get(0);
        for (T instrument : instruments) {
            if (instrument.riskScore() > highest.riskScore()) {
                highest = instrument;
            }
        }
        return highest;
    }

    public T lowestRisk() {
        if (instruments.isEmpty()) {
            throw new NoSuchElementException("No instruments.");
        }
        T lowest = instruments.get(0);
        for (T instrument : instruments) {
            if (instrument.riskScore() < lowest.riskScore()) {
                lowest = instrument;
            }
        }
        return lowest;
    }

    public List<T> getAboveRiskThreshold(double threshold) {
        List<T> filtered = new ArrayList<>();
        for (T instrument : instruments) {
            if (instrument.riskScore() > threshold) {
                filtered.add(instrument);
            }
        }
        return filtered;
    }
}
