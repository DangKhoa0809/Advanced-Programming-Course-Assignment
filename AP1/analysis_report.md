# Assignment Submission Strategy & Code Review

## Submission Strategy Overview

You have two versions of the code:
- **`/submission/`** — Simplified versions for **Problems 1–5** (each in its own subfolder)
- **`/src/`** — Full version with all 19 files for **Problems 6–8**

The idea is that Problems 1–5 don't need the later features (Visitor pattern, `accept()`, `Observable`, etc.), so you submit a simpler `Instrument.java` for those problems to avoid compilation errors from missing dependencies.

### ✅ Strategy Verdict: **Correct and Smart**

This strategy is sound. Each problem's submission only includes exactly the files that problem asks for, and the `Instrument.java` in `/submission/` doesn't reference `InstrumentVisitor` or `Priceable`/`Tradeable` (for problems 1–4), so there are no compilation errors.

---

## Per-Problem Analysis

### Problem 1: Instrument.java + Stock.java ✅

| Requirement | Status | Notes |
|---|---|---|
| `symbol` is `final String` | ✅ | |
| `name` is `String` | ✅ | |
| `currentPrice` is `double` | ✅ | |
| `lastUpdated` is `LocalDateTime` | ✅ | |
| `abstract double riskScore()` | ✅ | |
| `abstract String assetClass()` | ✅ | |
| `updatePrice()` throws on negative | ✅ | |
| `toString()` format | ✅ | Uses `Locale.US` for consistent formatting |
| Stock `marketCap` + `sector` | ✅ | |
| Stock risk thresholds (1B→7.5, 10B→5.0, else→3.0) | ✅ | |
| Stock `assetClass()` → "EQUITY" | ✅ | |
| **Files shipped:** Instrument.java, Stock.java | ✅ | Matches requirement |

---

### Problem 2: Instrument.java + Bond.java ✅

| Requirement | Status | Notes |
|---|---|---|
| Bond `couponRate` + `maturityYears` | ✅ | |
| `riskScore()`: >10 years → 4.0, else → 2.0 | ✅ | |
| `assetClass()` → "FIXED_INCOME" | ✅ | |
| `annualCouponPayment(units)` = units × price × rate / 100 | ✅ | |
| **Files shipped:** Instrument.java, Bond.java | ✅ | Matches requirement |

---

### Problem 3: Instrument.java + Derivative.java + Option.java + Future.java ✅

| Requirement | Status | Notes |
|---|---|---|
| Derivative abstract, extends Instrument | ✅ | |
| Derivative `assetClass()` → "DERIVATIVE" | ✅ | |
| Option fields: `strikePrice`, `isCall`, `expiryDays` | ✅ | |
| Option `riskScore()` → 8.5 | ✅ | |
| Option `isInTheMoney(spotPrice)` logic | ✅ | |
| Future fields: `contractSize`, `expiryDays` | ✅ | |
| Future `riskScore()` → 8.5 | ✅ | |
| **Files shipped:** Instrument.java, Derivative.java, Option.java, Future.java | ✅ | Matches requirement |

---

### Problem 4: Instrument.java + Stock.java + PricingStrategy.java + SimplePricingStrategy.java + RiskAdjustedPricingStrategy.java ✅

| Requirement | Status | Notes |
|---|---|---|
| `PricingStrategy` interface with `calculateFairValue()` + `strategyName()` | ✅ | `strategyName()` is a `default` method returning class name |
| `SimplePricingStrategy`: price × 1.05 | ✅ | |
| `RiskAdjustedPricingStrategy`: price × (1 + 0.01 × risk) | ✅ | |
| **Files shipped:** Instrument.java, Stock.java, PricingStrategy.java, SimplePricingStrategy.java, RiskAdjustedPricingStrategy.java | ✅ | Matches requirement |

---

### Problem 5: Instrument.java + Priceable.java + Tradeable.java + Stock.java

| Requirement | Status | Notes |
|---|---|---|
| `Tradeable` interface: `getSymbol()`, `getCurrentPriceValue()`, `isAvailableForTrading()`, default `getTradingInfo()` | ✅ | |
| `Priceable` interface: `getCurrentPriceValue()`, `getPriceChange()`, `getPriceChangePercent()` | ✅ | |
| Instrument implements both | ✅ | |
| `getPriceChange()` = currentPrice − previousPrice | ✅ | |
| `getPriceChangePercent()` = ((current − prev) / prev) × 100 | ✅ | |
| `isAvailableForTrading()` → returns `true` | ⚠️ | See issue below |
| **Files shipped:** Instrument.java, Priceable.java, Tradeable.java, Stock.java | ✅ | Matches requirement |

> [!WARNING]
> **`isAvailableForTrading()` discrepancy**: The spec says it should "return `true`". Your implementation returns `currentPrice > 0` instead of always returning `true`. While this is a reasonable real-world approach, the spec literally says "returns true". If the grader's test expects `true` even when price is 0, this could fail.

---

### Problem 6: Position, Observable/Observer, Portfolio ✅

| Requirement | Status | Notes |
|---|---|---|
| Position: `instrument`, `quantity`, `averageCostBasis` | ✅ | |
| `marketValue()` = qty × currentPrice | ✅ | |
| `unrealizedPnL()` = marketValue − qty × costBasis | ✅ | |
| `addQuantity()` with weighted average merging | ✅ | |
| `Observable<T>` / `Observer<T>` interfaces | ✅ | |
| Portfolio `addPosition()` creates/merges + notifies | ✅ | |
| Portfolio `removePosition()` throws `PositionNotFoundException` + notifies | ✅ | |
| `totalMarketValue()`, `totalUnrealizedPnL()` | ✅ | |
| `getPositionsSortedByValue()` descending | ✅ | |
| `revalueAll(PricingStrategy)` updates + notifies | ✅ | |

> [!NOTE]
> The `/src` version includes `allocationByAssetClass()` and `getPosition()` which are bonus methods not explicitly in the spec but don't cause issues.

---

### Problem 7: RiskAnalyzer ✅

| Requirement | Status | Notes |
|---|---|---|
| Generic `<T extends Instrument>` | ✅ | |
| `add(T instrument)` | ✅ | Also deduplicates by symbol |
| `averageRisk()` | ✅ | |
| `highestRisk()` | ✅ | |
| `lowestRisk()` | ✅ | |
| `getAboveRiskThreshold(double)` | ✅ | |

---

### Problem 8: InstrumentVisitor + TaxReportVisitor ✅

| Requirement | Status | Notes |
|---|---|---|
| `InstrumentVisitor` interface with `visit()` overloads | ✅ | |
| All subclasses implement `accept(InstrumentVisitor)` | ✅ | Stock, Bond, Option, Future all have it |
| Stock tax: 15% of currentPrice | ✅ | |
| Bond tax: 30% of annual coupon on 1 unit | ✅ | |
| Option/Future tax: 20% of currentPrice | ✅ | |
| Accumulates `totalTaxLiability` | ✅ | |
| `getReport()` formatted breakdown | ✅ | Matches test expectations |

---

## Potential Issues / Risks

### 1. ⚠️ `isAvailableForTrading()` — Problem 5
**Your code:** `return getCurrentPriceValue() > 0;`
**Spec says:** `returns true`

This could cause test failures if the grader tests with a zero-priced instrument.

**Recommendation:** Change to `return true;` in the `/submission/problem5/Instrument.java`.

### 2. ⚠️ Problem 5 — Missing files?
The instruction says "Upload necessary files" (implied). You're uploading **Instrument.java + Priceable.java + Tradeable.java + Stock.java**. This seems correct since Stock is needed to test the concrete Instrument subclass. However, double-check if the autograder expects only **Instrument.java + Priceable.java + Tradeable.java** (without Stock).

### 3. ✅ `/src` Derivative.java — No `accept()` method
`Derivative.java` in `/src` does NOT have `accept()`. Since Derivative is abstract, this is fine — the concrete subclasses (Option, Future) implement it directly. This is correct.

### 4. ⚠️ `strategyName()` — default method
The spec says `String strategyName()` is a method of the interface. You've implemented it as a `default` method returning `getClass().getSimpleName()`. This is a reasonable approach, but verify the test expects exactly the class name (e.g., "SimplePricingStrategy" vs a custom string).

---

## Summary

| Problem | Files Correct? | Code Correct? | Issues |
|---------|---------------|--------------|--------|
| 1 | ✅ | ✅ | None |
| 2 | ✅ | ✅ | None |
| 3 | ✅ | ✅ | None |
| 4 | ✅ | ✅ | Minor: `strategyName()` as default |
| 5 | ✅ | ⚠️ | `isAvailableForTrading()` should return `true` |
| 6 | ✅ | ✅ | None |
| 7 | ✅ | ✅ | None |
| 8 | ✅ | ✅ | Verified against test |

**Overall: Your submission strategy is correct.** The only actionable fix is the `isAvailableForTrading()` method in Problem 5's `Instrument.java` — change it from `currentPrice > 0` to simply `return true;`.
