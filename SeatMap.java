import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JPanel;

final class SeatMap extends JPanel {
    interface Listener {
        void selectionChanged();
    }

    private static final int TOP = 110;
    private static final int LABEL_W = 34;
    private static final int AISLE = 34;

    private Screen screen;
    private final Set<Seat> selected = new LinkedHashSet<>();
    private Seat hover;
    private Listener listener;

    SeatMap() {
        setOpaque(false);
        setToolTipText("");
        MouseAdapter m = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Seat s = seatAt(e.getX(), e.getY());
                if (s != hover) {
                    hover = s;
                    setCursor(s != null && !s.isBooked() ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = null;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                Seat s = seatAt(e.getX(), e.getY());
                if (s == null || s.isBooked()) {
                    return;
                }
                if (!selected.remove(s)) {
                    selected.add(s);
                }
                repaint();
                if (listener != null) {
                    listener.selectionChanged();
                }
            }
        };
        addMouseListener(m);
        addMouseMotionListener(m);
    }

    void setListener(Listener l) {
        this.listener = l;
    }

    void setScreen(Screen s) {
        this.screen = s;
        this.selected.clear();
        this.hover = null;
        revalidate();
        repaint();
        if (listener != null) {
            listener.selectionChanged();
        }
    }

    List<Seat> getSelected() {
        return new ArrayList<>(selected);
    }

    void removeFromSelection(Seat s) {
        if (selected.remove(s)) {
            repaint();
            if (listener != null) {
                listener.selectionChanged();
            }
        }
    }

    void clearSelection() {
        selected.clear();
        repaint();
        if (listener != null) {
            listener.selectionChanged();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(620, 520);
    }

    private double pitch() {
        int cols = screen.getCols();
        int rows = screen.getRows();
        double availW = getWidth() - 2 * LABEL_W - AISLE - 16;
        double availH = getHeight() - TOP - 8;
        return Math.min(Math.min(availW / cols, availH / rows), 58);
    }

    private double originX(double pitch) {
        double total = screen.getCols() * pitch + AISLE;
        return (getWidth() - total) / 2.0;
    }

    private double seatX(int c, double pitch) {
        return originX(pitch) + c * pitch + (c >= screen.getCols() / 2 ? AISLE : 0);
    }

    private double seatY(int r, double pitch) {
        return TOP + r * pitch;
    }

    private Seat seatAt(int px, int py) {
        if (screen == null) {
            return null;
        }
        double p = pitch();
        double size = p - 8;
        for (int r = 0; r < screen.getRows(); r++) {
            for (int c = 0; c < screen.getCols(); c++) {
                double x = seatX(c, p);
                double y = seatY(r, p);
                if (px >= x && px <= x + size && py >= y && py <= y + size) {
                    return screen.getSeat(r, c);
                }
            }
        }
        return null;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Seat s = seatAt(e.getX(), e.getY());
        if (s == null) {
            return null;
        }
        String base = s.getSeatId() + " · " + s.getType().getLabel() + " · " + Theme.money(s.getPrice());
        return s.isBooked() ? base + " · Booked" : base;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (screen == null) {
            return;
        }
        Graphics2D g2 = Theme.g2(g);
        double p = pitch();
        double size = p - 8;
        double total = screen.getCols() * p + AISLE;
        double x0 = originX(p);
        paintScreenLight(g2, x0, total, p);
        g2.setFont(Theme.font(java.awt.Font.BOLD, 12f));
        FontMetrics fm = g2.getFontMetrics();
        for (int r = 0; r < screen.getRows(); r++) {
            String label = Screen.rowLabel(r);
            double y = seatY(r, p) + size / 2 + fm.getAscent() / 2 - 1;
            g2.setColor(Theme.MUTED);
            g2.drawString(label, (float) (x0 - 24), (float) y);
            g2.drawString(label, (float) (x0 + total + 12), (float) y);
            for (int c = 0; c < screen.getCols(); c++) {
                paintSeat(g2, screen.getSeat(r, c), seatX(c, p), seatY(r, p), size);
            }
        }
        g2.dispose();
    }

    private void paintScreenLight(Graphics2D g2, double x0, double total, double p) {
        double cx = getWidth() / 2.0;
        double sw = total * 0.82;
        double sx = cx - sw / 2;
        double sy = 40;
        double bottom = TOP + screen.getRows() * p;
        Path2D cone = new Path2D.Double();
        cone.moveTo(sx, sy + 18);
        cone.quadTo(cx, sy - 14, sx + sw, sy + 18);
        cone.lineTo(x0 + total + 18, bottom);
        cone.lineTo(x0 - 18, bottom);
        cone.closePath();
        g2.setPaint(new GradientPaint(0, (float) sy, new Color(190, 215, 255, 46), 0, (float) bottom, new Color(190, 215, 255, 0)));
        g2.fill(cone);
        Path2D curve = new Path2D.Double();
        curve.moveTo(sx, sy + 18);
        curve.quadTo(cx, sy - 14, sx + sw, sy + 18);
        for (int i = 5; i >= 1; i--) {
            g2.setStroke(new BasicStroke(3 + i * 4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(150, 190, 255, 9));
            g2.draw(curve);
        }
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0xE3EDFF));
        g2.draw(curve);
        g2.setStroke(new BasicStroke(1f));
        g2.setFont(Theme.font(java.awt.Font.BOLD, 11f));
        FontMetrics fm = g2.getFontMetrics();
        String label = "S C R E E N";
        g2.setColor(Theme.MUTED);
        g2.drawString(label, (float) (cx - fm.stringWidth(label) / 2.0), (float) (sy + 46));
    }

    private void paintSeat(Graphics2D g2, Seat s, double x, double y, double size) {
        boolean booked = s.isBooked();
        boolean sel = selected.contains(s);
        boolean hov = s == hover && !booked;
        Color base = booked ? Theme.BOOKED : sel ? Theme.SELECTED : Theme.typeColor(s.getType());
        RoundRectangle2D back = new RoundRectangle2D.Double(x + size * 0.1, y, size * 0.8, size * 0.66, size * 0.42, size * 0.42);
        RoundRectangle2D cushion = new RoundRectangle2D.Double(x, y + size * 0.54, size, size * 0.46, size * 0.28, size * 0.28);
        if (sel) {
            g2.setColor(Theme.alpha(base, 40));
            g2.fill(new RoundRectangle2D.Double(x - 4, y - 4, size + 8, size + 8, size * 0.5, size * 0.5));
        }
        int fillAlpha = booked ? 255 : sel ? 255 : hov ? 120 : 62;
        g2.setColor(Theme.alpha(base, fillAlpha));
        g2.fill(back);
        g2.fill(cushion);
        if (!booked && !sel) {
            g2.setColor(Theme.alpha(base, hov ? 255 : 170));
            g2.setStroke(new BasicStroke(1.3f));
            g2.draw(back);
            g2.draw(cushion);
        }
        g2.setStroke(new BasicStroke(1f));
        String num = s.getSeatId().substring(1);
        g2.setFont(Theme.font(java.awt.Font.BOLD, (float) Math.max(9, Math.min(12.5, size * 0.28))));
        FontMetrics fm = g2.getFontMetrics();
        double cy = y + size * 0.33 + fm.getAscent() / 2.0 - 1;
        if (booked) {
            g2.setColor(new Color(0x5C6580));
            double cx = x + size / 2;
            double d = size * 0.11;
            double my = y + size * 0.33;
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new java.awt.geom.Line2D.Double(cx - d, my - d, cx + d, my + d));
            g2.draw(new java.awt.geom.Line2D.Double(cx + d, my - d, cx - d, my + d));
            g2.setStroke(new BasicStroke(1f));
        } else if (size >= 28) {
            g2.setColor(sel ? new Color(0x07261B) : hov ? Color.WHITE : Theme.alpha(base, 255));
            g2.drawString(num, (float) (x + (size - fm.stringWidth(num)) / 2), (float) cy);
        }
    }
}
