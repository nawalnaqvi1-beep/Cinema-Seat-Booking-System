public enum SeatType {
    STANDARD("Standard", 3000),
    PREMIUM("Premium", 5000),
    VIP("VIP", 8000);

    private final String label;
    private final int price;

    SeatType(String label, int price) {
        this.label = label;
        this.price = price;
    }

    public String getLabel() {
        return label;
    }

    public int getPrice() {
        return price;
    }
}
