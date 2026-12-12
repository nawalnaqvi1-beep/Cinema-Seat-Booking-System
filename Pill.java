import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

final class Pill extends JComponent {
    private String text;
    private Color fg;

    Pill(String text, Color fg) {
        this.text = text;
        this.fg = fg;
        setOpaque(false);
        setFont(Theme.font(java.awt.Font.BOLD, 11.5f));
    }

    static Pill forType(SeatType t) {
        return new Pill(t.getLabel(), Theme.typeColor(t));
    }

    void setType(SeatType t) {
        this.text = t.getLabel();
        this.fg = Theme.typeColor(t);
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 28, 26);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.g2(g);
        g2.setColor(Theme.alpha(fg, 34));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.setColor(fg);
        g2.fillOval(10, getHeight() / 2 - 3, 6, 6);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, 21, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
