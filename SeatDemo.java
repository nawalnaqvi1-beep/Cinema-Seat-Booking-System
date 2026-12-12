public class SeatDemo {
    public static void main(String[] args) {
        Screen screen = new Screen("Screen 1", "The Last Orbit", "Today 7:30 PM", 10, 12);
        screen.book("A1", "Ayesha Khan");
        screen.book("A2", "Ayesha Khan");
        screen.book("E6", "Omar Siddiqui");
        screen.book("J12", "Sara Malik");
        screen.book("A1", "Someone Else");
        screen.cancel("E6");

        System.out.println(screen.getScreenName() + " - " + screen.getMovie() + " (" + screen.getShowtime() + ")");
        for (int r = 0; r < screen.getRows(); r++) {
            StringBuilder line = new StringBuilder(Screen.rowLabel(r) + "  ");
            for (int c = 0; c < screen.getCols(); c++) {
                line.append(screen.getSeat(r, c).isBooked() ? "[X] " : "[ ] ");
            }
            System.out.println(line);
        }
        System.out.println();
        for (Seat s : screen.getBookedSeats()) {
            System.out.println("==>Seat: " + s + " ||" + s.getCustomer());
        }
        System.out.println();
        System.out.printf("Capacity: %d  Booked: %d  Available: %d  Revenue: %d%n",
                screen.countCapacity(), screen.countBooked(), screen.countAvailable(), screen.revenue());
    }
}
