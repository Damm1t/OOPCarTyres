package tyreshop;

public enum TyreSize {
    R15("185/65 R15", 0),
    R16("205/55 R16", 60_000),
    R17("225/45 R17", 115_000);

    private final String label;
    private final int surcharge;

    TyreSize(String label, int surcharge) {
        this.label = label;
        this.surcharge = surcharge;
    }

    public String label() {
        return label;
    }

    public int surcharge() {
        return surcharge;
    }
}
