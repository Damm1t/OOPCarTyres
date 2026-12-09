package tyreshop;

import java.util.Objects;

public final class StockTyre implements Tyre {
    private final Season season;
    private final TyreSize size;

    public StockTyre(Season season, TyreSize size) {
        this.season = Objects.requireNonNull(season);
        this.size = Objects.requireNonNull(size);
    }

    @Override
    public int unitPrice() {
        return season.basePrice() + size.surcharge();
    }

    @Override
    public String description() {
        return season.label() + " tyre, " + size.label();
    }
}
