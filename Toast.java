import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;
import javax.swing.Timer;

final class Toast extends JComponent {
    private String message = "";
    private boolean ok = true;
    private final Timer timer;

    Toast() {
        setOpaque(false);
        setFont(Theme.font(java.awt.Font.BOLD, 13f));
        timer = new Timer(3200, e -> setVisible(false));
        timer.setRepeats(false);
        setVisible(false);
    }

    void show(String message, boolean ok) {
        this.message = message;
        this.ok = ok;
        setVisible(true);
        revalidate();
        repaint();
        timer.restart();
        if (getParent() != null) {
            getParent().revalidate();
            getParent().repaint();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(message) + 62, 40);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.g2(g);
        int w = getWidth();
        int h = getHeight();
        Color accent = ok ? Theme.SELECTED : Theme.DANGER;
        g2.setColor(Theme.alpha(accent, 30));
        g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
        g2.setColor(Theme.alpha(accent, 110));
        g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
        g2.setColor(accent);
        g2.fillOval(16, h / 2 - 5, 10, 10);
        g2.setColor(Theme.CARD);
        if (ok) {
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawLine(19, h / 2, 21, h / 2 + 2);
            g2.drawLine(21, h / 2 + 2, 24, h / 2 - 2);
        } else {
            g2.fillRect(20, h / 2 - 3, 2, 4);
            g2.fillRect(20, h / 2 + 2, 2, 2);
        }
        g2.setFont(getFont());
        g2.setColor(accent);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(message, 38, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
