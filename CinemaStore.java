import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class CinemaStore {
    private CinemaStore() {
    }

    static Path defaultPath() {
        return Path.of(System.getProperty("user.home"), ".cinema-booking", "seats.dat");
    }

    static void save(Cinema cinema, Path file) {
        List<String> lines = new ArrayList<>();
        List<Screen> screens = cinema.getScreens();
        for (int i = 0; i < screens.size(); i++) {
            for (Seat s : screens.get(i).getBookedSeats()) {
                lines.add("BOOK|" + i + "|" + s.getSeatId() + "|" + s.getCustomer());
            }
        }
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    static Cinema load(Path file) {
        if (!Files.isRegularFile(file)) {
            return null;
        }
        try {
            Cinema cinema = Cinema.createDefault();
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] f = line.split("\\|", 4);
                if (f.length == 4 && f[0].equals("BOOK")) {
                    cinema.getScreen(Integer.parseInt(f[1])).book(f[2], f[3]);
                }
            }
            return cinema;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
