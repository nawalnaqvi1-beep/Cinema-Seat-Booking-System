import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

class Card extends JPanel {
    private final int radius;

    Card(int pad) {
        this(pad, 18);
    }

    Card(int pad, int radius) {
        this.radius = radius;
        setOpaque(false);
        setBorder(new EmptyBorder(pad, pad + 2, pad, pad + 2));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.g2(g);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Theme.CARD);
        g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
        g2.dispose();
        super.paintComponent(g);
    }
}
