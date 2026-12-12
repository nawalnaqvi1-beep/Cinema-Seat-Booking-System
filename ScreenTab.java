import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JToggleButton;

final class ScreenTab extends JToggleButton {
    private final Screen screen;

    ScreenTab(Screen screen) {
        this.screen = screen;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        setPreferredSize(new Dimension(200, 82));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.g2(g);
        int w = getWidth();
        int h = getHeight();
        boolean sel = isSelected();
        if (sel || getModel().isRollover()) {
            g2.setColor(sel ? Theme.CARD_HI : new Color(0x0F1424));
            g2.fillRoundRect(0, 0, w, h, 16, 16);
        }
        if (sel) {
            g2.setColor(Theme.ACCENT);
            g2.fillRoundRect(0, 16, 4, h - 32, 4, 4);
        }
        int pad = 18;
        g2.setFont(Theme.font(java.awt.Font.BOLD, 14f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(sel ? Color.WHITE : new Color(0xC3CBE0));
        g2.drawString(Theme.fit(screen.getMovie(), fm, w - pad * 2), pad, 28);
        g2.setFont(Theme.font(java.awt.Font.PLAIN, 12f));
        g2.setColor(Theme.MUTED);
        FontMetrics sm = g2.getFontMetrics();
        g2.drawString(Theme.fit(screen.getScreenName() + " · " + screen.getShowtime(), sm, w - pad * 2), pad, 47);
        int bw = w - pad * 2;
        int by = h - 18;
        g2.setColor(new Color(0x232B42));
        g2.fillRoundRect(pad, by, bw, 5, 5, 5);
        double ratio = (double) screen.countBooked() / screen.countCapacity();
        g2.setColor(ratio > 0.85 ? Theme.DANGER : Theme.ACCENT);
        g2.fillRoundRect(pad, by, Math.max(5, (int) (bw * ratio)), 5, 5, 5);
        g2.dispose();
    }
}
