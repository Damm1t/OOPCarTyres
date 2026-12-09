package tyreshop;

import java.util.Objects;

/** Forwards the component contract so subclasses can extend either operation. */
public abstract class TyreDecorator implements Tyre {
    private final Tyre inner;

    protected TyreDecorator(Tyre inner) {
        this.inner = Objects.requireNonNull(inner);
    }

    @Override
    public int unitPrice() {
        return inner.unitPrice();
    }

    @Override
    public String description() {
        return inner.description();
    }
}
