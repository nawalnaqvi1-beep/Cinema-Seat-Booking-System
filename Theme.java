import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.List;

final class Theme {
    static final Color BG = new Color(0x0A0D16);
    static final Color SIDEBAR = new Color(0x070910);
    static final Color CARD = new Color(0x121726);
    static final Color CARD_HI = new Color(0x1A2136);
    static final Color FIELD = new Color(0x0D1120);
    static final Color BORDER = new Color(0x242C44);
    static final Color TEXT = new Color(0xE9EDF7);
    static final Color MUTED = new Color(0x8A94AE);
    static final Color ACCENT = new Color(0xFF5A6E);
    static final Color ACCENT_DARK = new Color(0xE8455A);
    static final Color STANDARD = new Color(0x4C8DFF);
    static final Color PREMIUM = new Color(0xA78BFA);
    static final Color VIP = new Color(0xFBBF24);
    static final Color SELECTED = new Color(0x34D399);
    static final Color BOOKED = new Color(0x252C42);
    static final Color DANGER = new Color(0xF87171);

    private static final String FAMILY = pickFamily();

    private Theme() {
    }

    private static String pickFamily() {
        List<String> available = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String f : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Roboto", "Noto Sans", "Open Sans", "DejaVu Sans"}) {
            if (available.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }

    static Font font(int style, float size) {
        return new Font(FAMILY, style, 12).deriveFont(style, size);
    }

    static Graphics2D g2(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    static Color typeColor(SeatType t) {
        return switch (t) {
            case STANDARD -> STANDARD;
            case PREMIUM -> PREMIUM;
            case VIP -> VIP;
        };
    }

    static String money(int amount) {
        return "Rs " + String.format("%,d", amount);
    }

    static String fit(String text, FontMetrics fm, int width) {
        if (fm.stringWidth(text) <= width) {
            return text;
        }
        String t = text;
        while (t.length() > 1 && fm.stringWidth(t + "…") > width) {
            t = t.substring(0, t.length() - 1);
        }
        return t + "…";
    }
}
