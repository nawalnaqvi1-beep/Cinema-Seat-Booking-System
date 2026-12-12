import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

final class RoundedButton extends JButton {
    enum Kind {
        PRIMARY, SECONDARY, DANGER
    }

    private final Kind kind;

    RoundedButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.font(java.awt.Font.BOLD, 13.5f));
        setBorder(new EmptyBorder(12, 20, 12, 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.g2(g);
        boolean on = isEnabled();
        boolean hover = on && getModel().isRollover();
        boolean down = on && getModel().isPressed();
        int w = getWidth();
        int h = getHeight();
        Color fill;
        Color text;
        Color line = null;
        switch (kind) {
            case PRIMARY -> {
                fill = !on ? new Color(0x3A2A33) : down ? new Color(0xC93A4D) : hover ? Theme.ACCENT_DARK : Theme.ACCENT;
                text = on ? Color.WHITE : new Color(0x8A6F78);
            }
            case DANGER -> {
                fill = !on ? new Color(0x1E1A26) : down ? new Color(0x5A2229) : hover ? new Color(0x4A1D24) : new Color(0x3A1A21);
                text = on ? Theme.DANGER : new Color(0x6F5A62);
            }
            default -> {
                fill = down ? new Color(0x232C46) : hover ? new Color(0x20283F) : Theme.CARD_HI;
                text = on ? Theme.TEXT : new Color(0x5C6580);
                line = Theme.BORDER;
            }
        }
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
        if (line != null) {
            g2.setColor(line);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
        }
        g2.setFont(getFont());
        g2.setColor(text);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
