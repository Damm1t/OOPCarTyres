package tyreshop;

public final class CoveredTyre extends TyreDecorator {
    public static final int FEE = 25_000;

    public CoveredTyre(Tyre inner) {
        super(inner);
    }

    @Override
    public int unitPrice() {
        return super.unitPrice() + FEE;
    }

    @Override
    public String description() {
        return super.description() + " + 12-month puncture cover";
    }
}
