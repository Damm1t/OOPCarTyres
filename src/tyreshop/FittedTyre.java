package tyreshop;

import java.util.Objects;

public final class FittedTyre extends TyreDecorator {
    private final Fitting fitting;

    public FittedTyre(Tyre inner, Fitting fitting) {
        super(inner);
        this.fitting = Objects.requireNonNull(fitting);
        if (fitting == Fitting.SUPPLY_ONLY) {
            throw new IllegalArgumentException("Choose a workshop service for a fitted tyre.");
        }
    }

    @Override
    public int unitPrice() {
        return super.unitPrice() + fitting.fee();
    }

    @Override
    public String description() {
        return super.description() + " + " + fitting.label();
    }
}
