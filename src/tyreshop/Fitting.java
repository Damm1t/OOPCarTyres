package tyreshop;

/** Each order has exactly one fitting package. Fees apply to each tyre. */
public enum Fitting {
    SUPPLY_ONLY("Supply only", 0),
    FIT_BALANCE("Fit and balance", 35_000),
    FIT_BALANCE_RECYCLE("Fit, balance and recycle the old tyre", 45_000);

    private final String label;
    private final int fee;

    Fitting(String label, int fee) {
        this.label = label;
        this.fee = fee;
    }

    public String label() {
        return label;
    }

    public int fee() {
        return fee;
    }
}
