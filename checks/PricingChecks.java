import tyreshop.Fitting;
import tyreshop.Season;
import tyreshop.TyreOrder;
import tyreshop.TyreSize;

/** Run directly to verify the domain model without the console checkout. */
public final class PricingChecks {
    public static void main(String[] args) {
        int combinations = runAll();
        System.out.println("PASS | " + combinations + " catalogue combinations and covered fitting replacement.");
    }

    static int runAll() {
        checkFittingReplacementWithCover();
        return checkCatalogue();
    }

    private static void checkFittingReplacementWithCover() {
        TyreOrder original = new TyreOrder.Builder(Season.SUMMER, TyreSize.R15)
                .quantity(2).covered(true).fitting(Fitting.FIT_BALANCE).build();
        TyreOrder replacement = original.toBuilder().fitting(Fitting.FIT_BALANCE_RECYCLE).build();
        require(original.total() == 960_000, "Original quote with fitting and cover");
        require(replacement.unitPrice() == 490_000 && replacement.total() == 980_000,
                "Replacement must charge only the new fitting fee on each covered tyre");
        require(replacement.isCovered() && replacement.fitting() == Fitting.FIT_BALANCE_RECYCLE,
                "Keep cover and use the new fitting package");
        TyreOrder supplyOnly = replacement.toBuilder().fitting(Fitting.SUPPLY_ONLY).build();
        require(supplyOnly.total() == 890_000 && supplyOnly.isCovered(),
                "Removing fitting must retain the cover charge on each tyre");
    }

    private static int checkCatalogue() {
        int[] startingPrices = {420_000, 540_000, 485_000};
        int[] sizeExtras = {0, 60_000, 115_000};
        int[] fittingFees = {0, 35_000, 45_000};
        int cases = 0;
        for (Season season : Season.values()) {
            for (TyreSize size : TyreSize.values()) {
                for (Fitting fitting : Fitting.values()) {
                    for (boolean covered : new boolean[]{false, true}) {
                        for (int count = 1; count <= 5; count++) {
                            TyreOrder.Builder builder = new TyreOrder.Builder(season, size)
                                    .quantity(count).fitting(fitting).covered(covered);
                            TyreOrder order = builder.build();
                            int unit = startingPrices[season.ordinal()] + sizeExtras[size.ordinal()]
                                    + fittingFees[fitting.ordinal()] + (covered ? 25_000 : 0);
                            require(order.unitPrice() == unit && order.total() == count * unit, "Catalogue price");
                            require(order.size() == size && order.season() == season
                                    && order.fitting() == fitting && order.isCovered() == covered, "Selections");
                            require(order.description().contains(size.label())
                                    && order.description().contains(season.label()), "Base description");
                            require(order.description().contains("puncture cover") == covered, "Cover description");
                            if (fitting != Fitting.SUPPLY_ONLY) {
                                require(order.description().contains(fitting.label()), "Fitting description");
                            }
                            builder.covered(!covered).quantity(1);
                            require(order.isCovered() == covered && order.quantity() == count, "Immutable order");
                            TyreOrder copy = order.toBuilder().build();
                            require(copy.total() == order.total()
                                    && copy.description().equals(order.description()), "Builder round trip");
                            cases++;
                        }
                    }
                }
            }
        }
        for (int invalid : new int[]{0, 6}) {
            boolean rejected = false;
            try {
                new TyreOrder.Builder(Season.SUMMER, TyreSize.R15).quantity(invalid);
            } catch (IllegalArgumentException expected) {
                rejected = true;
            }
            require(rejected, "Quantity boundary");
        }
        return cases;
    }

    private static void require(boolean ok, String detail) {
        if (!ok) {
            throw new AssertionError(detail);
        }
    }
}
