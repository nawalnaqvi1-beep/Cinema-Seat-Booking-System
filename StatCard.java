import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;

final class StatCard extends Card {
    private final JLabel value = new JLabel("0");
    private final JLabel sub = new JLabel(" ");
    private final Color accent;

    StatCard(String title, Color accent) {
        super(18);
        this.accent = accent;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title.toUpperCase());
        t.setFont(Theme.font(java.awt.Font.BOLD, 11f));
        t.setForeground(Theme.MUTED);
        value.setFont(Theme.font(java.awt.Font.BOLD, 30f));
        value.setForeground(Theme.TEXT);
        sub.setFont(Theme.font(java.awt.Font.PLAIN, 12.5f));
        sub.setForeground(Theme.MUTED);
        t.setAlignmentX(LEFT_ALIGNMENT);
        value.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        add(t);
        add(Box.createVerticalStrut(6));
        add(value);
        add(Box.createVerticalStrut(2));
        add(sub);
    }

    void set(String v, String s) {
        value.setText(v);
        sub.setText(s);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = Theme.g2(g);
        int size = 36;
        int x = getWidth() - 18 - size;
        int y = 18;
        g2.setColor(Theme.alpha(accent, 40));
        g2.fillRoundRect(x, y, size, size, 12, 12);
        g2.setColor(accent);
        g2.fillRoundRect(x + 11, y + 11, 14, 14, 5, 5);
        g2.dispose();
    }
}
