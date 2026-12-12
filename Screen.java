import java.util.ArrayList;
import java.util.List;

public class Screen {
    private final String screenName;
    private final String movie;
    private final String showtime;
    private final Seat[][] seats;

    public Screen(String screenName, String movie, String showtime, int rows, int cols) {
        this.screenName = screenName;
        this.movie = movie;
        this.showtime = showtime;
        this.seats = new Seat[rows][cols];
        for (int r = 0; r < rows; r++) {
            SeatType type = typeForRow(r, rows);
            for (int c = 0; c < cols; c++) {
                seats[r][c] = new Seat(rowLabel(r) + (c + 1), type);
            }
        }
    }

    private static SeatType typeForRow(int row, int rows) {
        if (row >= rows - 2) {
            return SeatType.VIP;
        }
        if (row < rows * 0.3) {
            return SeatType.STANDARD;
        }
        return SeatType.PREMIUM;
    }

    public static String rowLabel(int row) {
        return String.valueOf((char) ('A' + row));
    }

    public String getScreenName() {
        return screenName;
    }

    public String getMovie() {
        return movie;
    }

    public String getShowtime() {
        return showtime;
    }

    public int getRows() {
        return seats.length;
    }

    public int getCols() {
        return seats.length == 0 ? 0 : seats[0].length;
    }

    public Seat getSeat(int row, int col) {
        return seats[row][col];
    }

    public Seat findSeat(String seatId) {
        for (Seat[] line : seats) {
            for (Seat s : line) {
                if (s.getSeatId().equalsIgnoreCase(seatId)) {
                    return s;
                }
            }
        }
        return null;
    }

    public boolean book(String seatId, String customer) {
        Seat s = findSeat(seatId);
        return s != null && s.book(customer);
    }

    public boolean cancel(String seatId) {
        Seat s = findSeat(seatId);
        return s != null && s.isBooked() && s.cancel() != null;
    }

    public List<Seat> getAllSeats() {
        List<Seat> all = new ArrayList<>();
        for (Seat[] line : seats) {
            for (Seat s : line) {
                all.add(s);
            }
        }
        return all;
    }

    public List<Seat> getBookedSeats() {
        List<Seat> booked = new ArrayList<>();
        for (Seat s : getAllSeats()) {
            if (s.isBooked()) {
                booked.add(s);
            }
        }
        return booked;
    }

    public List<Seat> getSeatsOf(String customer) {
        List<Seat> result = new ArrayList<>();
        for (Seat s : getBookedSeats()) {
            if (s.getCustomer().equalsIgnoreCase(customer)) {
                result.add(s);
            }
        }
        return result;
    }

    public int countCapacity() {
        return getRows() * getCols();
    }

    public int countBooked() {
        return getBookedSeats().size();
    }

    public int countAvailable() {
        return countCapacity() - countBooked();
    }

    public int revenue() {
        int total = 0;
        for (Seat s : getBookedSeats()) {
            total += s.getPrice();
        }
        return total;
    }
}
