import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

final class InputField extends JTextField {
    private final String placeholder;

    InputField(String placeholder, int columns) {
        super(columns);
        this.placeholder = placeholder;
        setOpaque(false);
        setBorder(new EmptyBorder(12, 16, 12, 16));
        setFont(Theme.font(java.awt.Font.PLAIN, 14f));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.ACCENT);
        setSelectionColor(new Color(0x5A2A36));
        setSelectedTextColor(Color.WHITE);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.g2(g);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(Theme.FIELD);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
        if (hasFocus()) {
            g2.setColor(Theme.alpha(Theme.ACCENT, 60));
            g2.setStroke(new BasicStroke(4f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(1.5f));
        } else {
            g2.setColor(Theme.BORDER);
        }
        g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
        g2.dispose();
        super.paintComponent(g);
        if (getText().isEmpty() && placeholder != null) {
            Graphics2D p = Theme.g2(g);
            p.setFont(getFont());
            p.setColor(new Color(0x5C6580));
            FontMetrics fm = p.getFontMetrics();
            p.drawString(placeholder, getInsets().left, (h - fm.getHeight()) / 2 + fm.getAscent());
            p.dispose();
        }
    }
}
