public class MethodsUsed {
    public static void main(String[] args) {
        Seat[] seats = new Seat[10];
        seats = getSeats(seats);
        display(seats);
    }

    public static void display(Seat[] seats) {
        for (int i = 0; i < seats.length; i++) {
            System.out.println("==>Seat: " + seats[i]);
        }
    }

    public static Seat[] getSeats(Seat[] seats) {
        for (int i = 0; i < seats.length; i++) {
            seats[i] = new Seat("S" + (i + 1), SeatType.PREMIUM);
        }
        return seats;
    }
}
