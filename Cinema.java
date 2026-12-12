import java.util.ArrayList;
import java.util.List;

public class Cinema {
    private final String name;
    private final List<Screen> screens = new ArrayList<>();

    public Cinema(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addScreen(Screen s) {
        screens.add(s);
    }

    public List<Screen> getScreens() {
        return new ArrayList<>(screens);
    }

    public Screen getScreen(int index) {
        return screens.get(index);
    }

    public int getScreenIndex(Screen s) {
        return screens.indexOf(s);
    }

    public int totalRevenue() {
        int total = 0;
        for (Screen s : screens) {
            total += s.revenue();
        }
        return total;
    }

    public static Cinema createDefault() {
        Cinema cinema = new Cinema("Grand Cinema");
        cinema.addScreen(new Screen("Screen 1", "The Last Orbit", "Today · 7:30 PM", 10, 12));
        cinema.addScreen(new Screen("Screen 2", "Midnight Express", "Today · 9:45 PM", 9, 12));
        cinema.addScreen(new Screen("Screen 3", "Desert Bloom", "Tomorrow · 6:00 PM", 8, 10));
        return cinema;
    }
}
