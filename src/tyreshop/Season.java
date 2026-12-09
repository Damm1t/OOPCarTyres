package tyreshop;

/** Catalogue starting prices for the three product ranges, in whole UZS. */
public enum Season {
    SUMMER("Summer", 420_000),
    WINTER("Winter", 540_000),
    ALL_SEASON("All-season", 485_000);

    private final String label;
    private final int basePrice;

    Season(String label, int basePrice) {
        this.label = label;
        this.basePrice = basePrice;
    }

    public String label() {
        return label;
    }

    public int basePrice() {
        return basePrice;
    }
}
