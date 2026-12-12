import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

final class ConfirmDialog extends JDialog {
    private boolean confirmed;

    private ConfirmDialog(Frame owner, String title, String message, String confirmText) {
        super(owner, title, true);
        JPanel root = new JPanel(new BorderLayout(0, 22));
        root.setBackground(Theme.CARD);
        root.setBorder(BorderFactory.createEmptyBorder(28, 30, 24, 30));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(Theme.font(java.awt.Font.BOLD, 21f));
        t.setForeground(Theme.TEXT);
        t.setAlignmentX(LEFT_ALIGNMENT);
        JLabel m = new JLabel("<html><body style='width:330px'>" + message + "</body></html>");
        m.setFont(Theme.font(java.awt.Font.PLAIN, 14f));
        m.setForeground(Theme.MUTED);
        m.setAlignmentX(LEFT_ALIGNMENT);
        head.add(t);
        head.add(javax.swing.Box.createVerticalStrut(8));
        head.add(m);
        root.add(head, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        RoundedButton cancel = new RoundedButton("Keep booking", RoundedButton.Kind.SECONDARY);
        RoundedButton ok = new RoundedButton(confirmText, RoundedButton.Kind.DANGER);
        cancel.addActionListener(e -> dispose());
        ok.addActionListener(e -> {
            confirmed = true;
            dispose();
        });
        footer.add(cancel);
        footer.add(ok);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(ok);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setSize(Math.max(getWidth(), 460), getHeight());
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    static boolean ask(Frame owner, String title, String message, String confirmText) {
        ConfirmDialog d = new ConfirmDialog(owner, title, message, confirmText);
        d.setVisible(true);
        return d.confirmed;
    }
}
