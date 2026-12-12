import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

final class SummaryCard extends Card {
    private static final class TrackingPanel extends JPanel implements javax.swing.Scrollable {
        TrackingPanel() {
            super(new BorderLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return 64;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private final CinemaApp app;
    private final SeatMap map;
    private final JPanel list = new JPanel();
    private final JLabel heading = new JLabel("Your selection");
    private final JLabel countLabel = new JLabel();
    private final JLabel total = new JLabel();
    private final InputField name = new InputField("Customer name", 16);
    private final RoundedButton confirm = new RoundedButton("Confirm booking", RoundedButton.Kind.PRIMARY);
    private final RoundedButton clear = new RoundedButton("Clear selection", RoundedButton.Kind.SECONDARY);

    SummaryCard(CinemaApp app, SeatMap map) {
        super(22);
        this.app = app;
        this.map = map;
        setLayout(new BorderLayout(0, 14));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel caption = new JLabel("BOOKING SUMMARY");
        caption.setFont(Theme.font(java.awt.Font.BOLD, 11f));
        caption.setForeground(Theme.MUTED);
        caption.setAlignmentX(LEFT_ALIGNMENT);
        heading.setFont(Theme.font(java.awt.Font.BOLD, 21f));
        heading.setForeground(Theme.TEXT);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        countLabel.setFont(Theme.font(java.awt.Font.PLAIN, 13f));
        countLabel.setForeground(Theme.MUTED);
        countLabel.setAlignmentX(LEFT_ALIGNMENT);
        top.add(caption);
        top.add(Box.createVerticalStrut(10));
        top.add(heading);
        top.add(Box.createVerticalStrut(2));
        top.add(countLabel);
        add(top, BorderLayout.NORTH);

        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        JPanel wrap = new TrackingPanel();
        wrap.setOpaque(false);
        wrap.add(list, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(wrap);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scroll.getVerticalScrollBar().setBackground(Theme.CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.setAlignmentX(LEFT_ALIGNMENT);
        totalRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JLabel totalCaption = new JLabel("Total");
        totalCaption.setFont(Theme.font(java.awt.Font.PLAIN, 14f));
        totalCaption.setForeground(Theme.MUTED);
        total.setFont(Theme.font(java.awt.Font.BOLD, 24f));
        total.setForeground(Theme.TEXT);
        totalRow.add(totalCaption, BorderLayout.WEST);
        totalRow.add(total, BorderLayout.EAST);
        bottom.add(totalRow);
        bottom.add(Box.createVerticalStrut(14));
        name.setAlignmentX(LEFT_ALIGNMENT);
        name.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        bottom.add(name);
        bottom.add(Box.createVerticalStrut(12));
        confirm.setAlignmentX(LEFT_ALIGNMENT);
        confirm.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        clear.setAlignmentX(LEFT_ALIGNMENT);
        clear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        bottom.add(confirm);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(clear);
        add(bottom, BorderLayout.SOUTH);

        confirm.addActionListener(e -> {
            if (app.book(map.getSelected(), name.getText())) {
                name.setText("");
            }
        });
        clear.addActionListener(e -> map.clearSelection());
        name.addActionListener(e -> confirm.doClick());
        update();
    }

    void update() {
        List<Seat> seats = map.getSelected();
        list.removeAll();
        int sum = 0;
        for (Seat s : seats) {
            sum += s.getPrice();
            list.add(row(s));
        }
        if (seats.isEmpty()) {
            JLabel hint = new JLabel("<html>Pick seats on the map to start a booking. Colours show seat class and price.</html>");
            hint.setFont(Theme.font(java.awt.Font.PLAIN, 13.5f));
            hint.setForeground(Theme.MUTED);
            list.add(hint);
        }
        countLabel.setText(seats.isEmpty() ? "No seats selected" : seats.size() + (seats.size() == 1 ? " seat selected" : " seats selected"));
        total.setText(Theme.money(sum));
        confirm.setEnabled(!seats.isEmpty());
        clear.setEnabled(!seats.isEmpty());
        list.revalidate();
        list.repaint();
    }

    private JPanel row(Seat s) {
        JPanel p = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setColor(Theme.CARD_HI);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 10));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        p.setAlignmentX(LEFT_ALIGNMENT);
        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setColor(Theme.typeColor(s.getType()));
                g2.fillRoundRect(0, getHeight() / 2 - 6, 12, 12, 5, 5);
                g2.dispose();
            }
        };
        dot.setOpaque(false);
        dot.setPreferredSize(new Dimension(12, 12));
        p.add(dot, BorderLayout.WEST);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel id = new JLabel("Seat " + s.getSeatId());
        id.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        id.setForeground(Theme.TEXT);
        JLabel type = new JLabel(s.getType().getLabel());
        type.setFont(Theme.font(java.awt.Font.PLAIN, 12f));
        type.setForeground(Theme.MUTED);
        text.add(id);
        text.add(type);
        p.add(text, BorderLayout.CENTER);
        JPanel right = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        JLabel price = new JLabel(Theme.money(s.getPrice()));
        price.setFont(Theme.font(java.awt.Font.BOLD, 13.5f));
        price.setForeground(Theme.TEXT);
        boolean[] over = {false};
        JPanel remove = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.g2(g);
                g2.setColor(over[0] ? Theme.DANGER : Theme.MUTED);
                g2.setStroke(new java.awt.BasicStroke(1.8f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.drawLine(cx - 4, cy - 4, cx + 4, cy + 4);
                g2.drawLine(cx + 4, cy - 4, cx - 4, cy + 4);
                g2.dispose();
            }
        };
        remove.setOpaque(false);
        remove.setPreferredSize(new Dimension(20, 20));
        remove.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        remove.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                map.removeFromSelection(s);
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                over[0] = true;
                remove.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                over[0] = false;
                remove.repaint();
            }
        });
        right.add(price);
        right.add(remove);
        p.add(right, BorderLayout.EAST);
        JPanel spaced = new JPanel(new BorderLayout());
        spaced.setOpaque(false);
        spaced.setAlignmentX(LEFT_ALIGNMENT);
        spaced.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        spaced.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        spaced.add(p, BorderLayout.CENTER);
        return spaced;
    }
}
