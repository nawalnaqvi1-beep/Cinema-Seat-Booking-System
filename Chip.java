import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JToggleButton;
import javax.swing.border.EmptyBorder;

final class Chip extends JToggleButton {
    Chip(String text) {
        super(text);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.font(java.awt.Font.BOLD, 12.5f));
        setBorder(new EmptyBorder(9, 18, 9, 18));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.g2(g);
        int w = getWidth();
        int h = getHeight();
        boolean sel = isSelected();
        boolean hover = getModel().isRollover();
        g2.setColor(sel ? Theme.ACCENT : hover ? new Color(0x20283F) : Theme.CARD_HI);
        g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
        if (!sel) {
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
        }
        g2.setFont(getFont());
        g2.setColor(sel ? Color.WHITE : Theme.TEXT);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
