package tyreshop;

import java.util.Objects;

/** An immutable quote for a quantity of identically configured tyres. */
public final class TyreOrder {
    public static final int MAX_QUANTITY = 5;
    private final Season season;
    private final TyreSize size;
    private final int quantity;
    private final Fitting fitting;
    private final boolean covered;
    private final Tyre tyre;

    private TyreOrder(Builder builder) {
        season = builder.season;
        size = builder.size;
        quantity = builder.quantity;
        fitting = builder.fitting;
        covered = builder.covered;

        Tyre configured = new StockTyre(season, size);
        if (fitting != Fitting.SUPPLY_ONLY) {
            configured = new FittedTyre(configured, fitting);
        }
        if (covered) {
            configured = new CoveredTyre(configured);
        }
        tyre = configured;
    }

    public int unitPrice() {
        return tyre.unitPrice();
    }

    public int total() {
        return unitPrice() * quantity;
    }

    public String description() {
        return tyre.description();
    }

    public TyreSize size() {
        return size;
    }

    public Season season() {
        return season;
    }

    public int quantity() {
        return quantity;
    }

    public Fitting fitting() {
        return fitting;
    }

    public boolean isCovered() {
        return covered;
    }

    public Builder toBuilder() {
        return new Builder(season, size).quantity(quantity).fitting(fitting).covered(covered);
    }

    public static final class Builder {
        private final Season season;
        private TyreSize size;
        private int quantity = 1;
        private Fitting fitting = Fitting.SUPPLY_ONLY;
        private boolean covered;

        public Builder(Season season, TyreSize size) {
            this.season = Objects.requireNonNull(season);
            this.size = Objects.requireNonNull(size);
        }

        public Builder size(TyreSize value) {
            size = Objects.requireNonNull(value);
            return this;
        }

        public Builder quantity(int value) {
            if (value < 1 || value > MAX_QUANTITY) {
                throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY + ".");
            }
            quantity = value;
            return this;
        }

        public Builder fitting(Fitting value) {
            fitting = Objects.requireNonNull(value);
            return this;
        }

        public Builder covered(boolean value) {
            covered = value;
            return this;
        }

        public TyreOrder build() {
            return new TyreOrder(this);
        }
    }
}
