public class Seat {
    private final String seatId;
    private final SeatType type;
    private String customer;

    public Seat(String seatId, SeatType type) {
        this.seatId = seatId;
        this.type = type;
    }

    public String getSeatId() {
        return seatId;
    }

    public SeatType getType() {
        return type;
    }

    public int getPrice() {
        return type.getPrice();
    }

    public String getCustomer() {
        return customer;
    }

    public boolean isBooked() {
        return customer != null;
    }

    public boolean book(String customer) {
        if (isBooked() || customer == null || customer.isBlank()) {
            return false;
        }
        this.customer = customer.trim();
        return true;
    }

    public String cancel() {
        String previous = customer;
        customer = null;
        return previous;
    }

    @Override
    public String toString() {
        return String.format("%s ||%d ||%s", seatId, getPrice(), type.getLabel());
    }
}
