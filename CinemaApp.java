import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Path2D;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;

public final class CinemaApp extends JFrame {
    private final Cinema cinema;
    private final Path file;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final BookingView bookingView;
    private final BookingsView bookingsView;
    private final Toast toast = new Toast();
    private final JLabel title = new JLabel();
    private final JLabel subtitle = new JLabel();
    private final List<ScreenTab> tabs = new ArrayList<>();
    private final Chip mapChip = new Chip("Seat map");
    private final Chip listChip = new Chip("Bookings");
    private final JLabel revenueValue = new JLabel();
    private Screen current;

    CinemaApp(Cinema cinema, Path file) {
        super("Grand Cinema — Seat Booking");
        this.cinema = cinema;
        this.file = file;
        this.bookingView = new BookingView(this);
        this.bookingsView = new BookingsView(this);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                persist();
                dispose();
                System.exit(0);
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG);
        main.setBorder(BorderFactory.createEmptyBorder(26, 30, 24, 30));
        main.add(buildHeader(), BorderLayout.NORTH);
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        content.add(bookingView, "map");
        content.add(bookingsView, "list");
        main.add(content, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);

        setContentPane(root);
        setMinimumSize(new Dimension(1200, 760));
        setSize(1400, 840);
        setLocationRelativeTo(null);
        selectScreen(0);
        showView("map");
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(262, 10));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(28, 20, 24, 20));

        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setPaint(new GradientPaint(0, 0, new Color(0xFF7A8A), getWidth(), getHeight(), new Color(0xE8455A)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(Color.WHITE);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                Path2D tri = new Path2D.Double();
                tri.moveTo(cx - 6, cy - 10);
                tri.lineTo(cx + 11, cy);
                tri.lineTo(cx - 6, cy + 10);
                tri.closePath();
                g2.fill(tri);
                g2.dispose();
            }
        };
        logo.setOpaque(false);
        logo.setPreferredSize(new Dimension(42, 42));
        brand.add(logo, BorderLayout.WEST);
        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        JLabel app = new JLabel(cinema.getName());
        app.setFont(Theme.font(Font.BOLD, 17f));
        app.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Seat reservations");
        sub.setFont(Theme.font(Font.PLAIN, 12.5f));
        sub.setForeground(Theme.MUTED);
        names.add(Box.createVerticalGlue());
        names.add(app);
        names.add(sub);
        names.add(Box.createVerticalGlue());
        brand.add(names, BorderLayout.CENTER);
        side.add(brand);
        side.add(Box.createVerticalStrut(34));

        JLabel menu = new JLabel("NOW SHOWING");
        menu.setFont(Theme.font(Font.BOLD, 11f));
        menu.setForeground(new Color(0x5C6580));
        menu.setAlignmentX(LEFT_ALIGNMENT);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 8, 10, 0));
        side.add(menu);

        ButtonGroup group = new ButtonGroup();
        List<Screen> screens = cinema.getScreens();
        for (int i = 0; i < screens.size(); i++) {
            int index = i;
            ScreenTab tab = new ScreenTab(screens.get(i));
            tab.setAlignmentX(LEFT_ALIGNMENT);
            tab.addActionListener(e -> selectScreen(index));
            group.add(tab);
            tabs.add(tab);
            side.add(tab);
            side.add(Box.createVerticalStrut(6));
        }
        side.add(Box.createVerticalGlue());

        JPanel total = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setColor(new Color(0x0F1424));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        total.setOpaque(false);
        total.setAlignmentX(LEFT_ALIGNMENT);
        total.setMaximumSize(new Dimension(Integer.MAX_VALUE, 86));
        total.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel tl = new JLabel("TOTAL REVENUE");
        tl.setFont(Theme.font(Font.BOLD, 11f));
        tl.setForeground(Theme.MUTED);
        revenueValue.setFont(Theme.font(Font.BOLD, 22f));
        revenueValue.setForeground(Theme.VIP);
        total.add(tl, BorderLayout.NORTH);
        total.add(revenueValue, BorderLayout.CENTER);
        side.add(total);
        return side;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        title.setFont(Theme.font(Font.BOLD, 28f));
        title.setForeground(Theme.TEXT);
        subtitle.setFont(Theme.font(Font.PLAIN, 14f));
        subtitle.setForeground(Theme.MUTED);
        titles.add(title);
        titles.add(Box.createVerticalStrut(2));
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        ButtonGroup g = new ButtonGroup();
        g.add(mapChip);
        g.add(listChip);
        mapChip.setSelected(true);
        mapChip.addActionListener(e -> showView("map"));
        listChip.addActionListener(e -> showView("list"));
        right.add(toast);
        right.add(mapChip);
        right.add(listChip);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    void showView(String name) {
        cards.show(content, name);
        if (name.equals("map")) {
            mapChip.setSelected(true);
        } else {
            listChip.setSelected(true);
        }
    }

    void selectScreen(int index) {
        current = cinema.getScreen(index);
        tabs.get(index).setSelected(true);
        title.setText(current.getMovie());
        subtitle.setText(current.getScreenName() + "  ·  " + current.getShowtime() + "  ·  " + current.countCapacity() + " seats");
        bookingView.setScreen(current);
        bookingsView.setScreen(current);
        refreshSide();
    }

    private void refreshSide() {
        revenueValue.setText(Theme.money(cinema.totalRevenue()));
        for (ScreenTab t : tabs) {
            t.repaint();
        }
    }

    private void persist() {
        CinemaStore.save(cinema, file);
    }

    private void changed(String message, boolean ok) {
        persist();
        bookingView.refresh();
        bookingsView.refresh();
        refreshSide();
        toast.show(message, ok);
    }

    boolean book(List<Seat> seats, String customer) {
        String who = customer == null ? "" : customer.replace("|", " ").trim();
        if (seats.isEmpty()) {
            toast.show("Select at least one seat", false);
            return false;
        }
        if (who.isEmpty()) {
            toast.show("Enter the customer name", false);
            return false;
        }
        for (Seat s : seats) {
            if (s.isBooked()) {
                toast.show("Seat " + s.getSeatId() + " is already booked", false);
                return false;
            }
        }
        int total = 0;
        StringBuilder ids = new StringBuilder();
        for (Seat s : seats) {
            s.book(who);
            total += s.getPrice();
            ids.append(ids.length() == 0 ? "" : ", ").append(s.getSeatId());
        }
        bookingView.clearSelection();
        changed("Booked " + ids + " for " + who + " · " + Theme.money(total), true);
        return true;
    }

    void cancelSeat(String seatId) {
        Seat s = current.findSeat(seatId);
        if (s == null || !s.isBooked()) {
            return;
        }
        String who = s.getCustomer();
        if (!ConfirmDialog.ask(this, "Cancel booking", "Seat " + seatId + " booked by " + who + " will be released and become available again.", "Cancel booking")) {
            return;
        }
        current.cancel(seatId);
        changed("Seat " + seatId + " released", true);
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            UIManager.put("ToolTip.background", new Color(0x1F2740));
            UIManager.put("ToolTip.foreground", Color.WHITE);
            UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            UIManager.put("ToolTip.font", Theme.font(Font.PLAIN, 12.5f));
            ToolTipManager.sharedInstance().setInitialDelay(150);
            Path path = CinemaStore.defaultPath();
            Cinema cinema = CinemaStore.load(path);
            if (cinema == null) {
                cinema = Cinema.createDefault();
                CinemaStore.save(cinema, path);
            }
            new CinemaApp(cinema, path).setVisible(true);
        });
    }
}
