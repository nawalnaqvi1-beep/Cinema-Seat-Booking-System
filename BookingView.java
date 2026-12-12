import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

final class BookingView extends JPanel {
    private final StatCard available = new StatCard("Available seats", Theme.SELECTED);
    private final StatCard booked = new StatCard("Booked seats", Theme.ACCENT);
    private final StatCard occupancy = new StatCard("Occupancy", Theme.PREMIUM);
    private final StatCard revenue = new StatCard("Revenue", Theme.VIP);
    private final SeatMap map = new SeatMap();
    private final SummaryCard summary;
    private Screen screen;

    BookingView(CinemaApp app) {
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        summary = new SummaryCard(app, map);
        map.setListener(summary::update);

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(available);
        stats.add(booked);
        stats.add(occupancy);
        stats.add(revenue);
        add(stats, BorderLayout.NORTH);

        Card mapCard = new Card(18);
        mapCard.setLayout(new BorderLayout(0, 6));
        mapCard.add(map, BorderLayout.CENTER);
        mapCard.add(legend(), BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(mapCard, BorderLayout.CENTER);
        JPanel east = new JPanel(new BorderLayout());
        east.setOpaque(false);
        east.setPreferredSize(new Dimension(340, 10));
        east.add(summary, BorderLayout.CENTER);
        center.add(east, BorderLayout.EAST);
        add(center, BorderLayout.CENTER);
    }

    private JComponent legend() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 6));
        p.setOpaque(false);
        for (SeatType t : SeatType.values()) {
            p.add(item(t.getLabel() + "  " + Theme.money(t.getPrice()), Theme.typeColor(t)));
        }
        p.add(item("Selected", Theme.SELECTED));
        p.add(item("Booked", new Color(0x4A5578)));
        return p;
    }

    private JComponent item(String text, Color c) {
        JLabel l = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setColor(c);
                g2.fillRoundRect(0, getHeight() / 2 - 6, 12, 12, 5, 5);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        l.setForeground(Theme.MUTED);
        l.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        return l;
    }

    void setScreen(Screen s) {
        this.screen = s;
        map.setScreen(s);
        refresh();
    }

    void refresh() {
        if (screen == null) {
            return;
        }
        int cap = screen.countCapacity();
        int b = screen.countBooked();
        available.set(String.valueOf(screen.countAvailable()), "of " + cap + " seats");
        booked.set(String.valueOf(b), "Reserved for this show");
        occupancy.set(Math.round(100.0 * b / cap) + "%", "Seat occupancy");
        revenue.set(Theme.money(screen.revenue()), "Ticket sales");
        map.repaint();
        summary.update();
    }

    void clearSelection() {
        map.clearSelection();
    }
}
