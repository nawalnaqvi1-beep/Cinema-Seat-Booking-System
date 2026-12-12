import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;

final class BookingsView extends JPanel {
    private static final String[] COLUMNS = {"SEAT", "CLASS", "PRICE", "CUSTOMER"};

    private final CinemaApp app;
    private final Model model = new Model();
    private final JTable table;
    private final TableRowSorter<Model> sorter = new TableRowSorter<>(model);
    private final InputField search = new InputField("Search by seat or customer", 24);
    private final JLabel count = new JLabel();
    private final RoundedButton cancel = new RoundedButton("Cancel booking", RoundedButton.Kind.DANGER);
    private Screen screen;
    private SeatType filter;

    private final class Model extends AbstractTableModel {
        private List<Seat> rows = new ArrayList<>();

        void reload() {
            rows = screen == null ? new ArrayList<>() : screen.getBookedSeats();
            fireTableDataChanged();
        }

        Seat at(int row) {
            return rows.get(row);
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int c) {
            return COLUMNS[c];
        }

        @Override
        public Object getValueAt(int r, int c) {
            return rows.get(r);
        }
    }

    BookingsView(CinemaApp app) {
        this.app = app;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        table = new JTable(model) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    Graphics2D g2 = Theme.g2(g);
                    g2.setFont(Theme.font(Font.BOLD, 15f));
                    g2.setColor(Theme.MUTED);
                    String msg = "No bookings to show";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, 80);
                    g2.dispose();
                }
            }
        };
        styleTable();
        add(buildToolbar(), BorderLayout.NORTH);
        add(buildTableCard(), BorderLayout.CENTER);
        updateButtons();
    }

    private JComponent buildToolbar() {
        Card card = new Card(14, 16);
        card.setLayout(new BorderLayout());
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        search.setPreferredSize(new Dimension(320, 44));
        left.add(search);
        ButtonGroup group = new ButtonGroup();
        Chip all = new Chip("All");
        all.setSelected(true);
        all.addActionListener(e -> {
            filter = null;
            applyFilter();
        });
        group.add(all);
        left.add(all);
        for (SeatType t : SeatType.values()) {
            Chip c = new Chip(t.getLabel());
            c.addActionListener(e -> {
                filter = t;
                applyFilter();
            });
            group.add(c);
            left.add(c);
        }
        card.add(left, BorderLayout.WEST);
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
        return card;
    }

    private JComponent buildTableCard() {
        Card card = new Card(8, 18);
        card.setLayout(new BorderLayout());
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 12));
        count.setFont(Theme.font(Font.BOLD, 14f));
        count.setForeground(Theme.TEXT);
        head.add(count, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        cancel.addActionListener(e -> {
            Seat s = selectedSeat();
            if (s != null) {
                app.cancelSeat(s.getSeatId());
            }
        });
        actions.add(cancel);
        head.add(actions, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        scroll.getVerticalScrollBar().setBackground(Theme.CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void styleTable() {
        table.setRowHeight(54);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(Theme.CARD);
        table.setSelectionBackground(Theme.CARD_HI);
        table.setSelectionForeground(Theme.TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(sorter);
        table.setBorder(null);

        List<Function<Seat, Comparable<?>>> keys = List.of(
                s -> s.getSeatId().charAt(0) * 1000 + Integer.parseInt(s.getSeatId().substring(1)),
                s -> s.getType().ordinal(),
                Seat::getPrice,
                s -> s.getCustomer().toLowerCase());
        for (int i = 0; i < keys.size(); i++) {
            Function<Seat, Comparable<?>> key = keys.get(i);
            sorter.setComparator(i, (Comparator<Object>) (a, b) -> compare(key.apply((Seat) a), key.apply((Seat) b)));
        }

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(10, 40));
        header.setDefaultRenderer(new HeaderRenderer());
        header.setBackground(Theme.CARD);
        header.setBorder(null);

        table.getColumnModel().getColumn(0).setPreferredWidth(110);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(320);
        table.getColumnModel().getColumn(0).setCellRenderer(new TextRenderer(0));
        table.getColumnModel().getColumn(1).setCellRenderer(new PillRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new TextRenderer(2));
        table.getColumnModel().getColumn(3).setCellRenderer(new TextRenderer(3));
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int compare(Comparable a, Comparable b) {
        return a.compareTo(b);
    }

    private Seat selectedSeat() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return model.at(table.convertRowIndexToModel(row));
    }

    private void updateButtons() {
        cancel.setEnabled(selectedSeat() != null);
    }

    private void applyFilter() {
        String q = search.getText().trim().toLowerCase();
        sorter.setRowFilter(new RowFilter<Model, Integer>() {
            @Override
            public boolean include(Entry<? extends Model, ? extends Integer> entry) {
                Seat s = entry.getModel().at(entry.getIdentifier());
                if (filter != null && s.getType() != filter) {
                    return false;
                }
                return q.isEmpty() || (s.getSeatId() + " " + s.getCustomer()).toLowerCase().contains(q);
            }
        });
        updateCount();
    }

    private void updateCount() {
        int shown = table.getRowCount();
        int total = model.getRowCount();
        int sum = 0;
        for (int i = 0; i < shown; i++) {
            sum += model.at(table.convertRowIndexToModel(i)).getPrice();
        }
        String label = shown == total ? total + (total == 1 ? " booking" : " bookings") : shown + " of " + total + " bookings";
        count.setText(label + "  ·  " + Theme.money(sum));
        updateButtons();
    }

    void setScreen(Screen s) {
        this.screen = s;
        refresh();
    }

    void refresh() {
        model.reload();
        applyFilter();
    }

    private static final class HeaderRenderer implements TableCellRenderer {
        private final JLabel label = new JLabel();

        HeaderRenderer() {
            label.setOpaque(true);
            label.setBackground(Theme.CARD);
            label.setFont(Theme.font(Font.BOLD, 11f));
            label.setForeground(Theme.MUTED);
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(0, 18, 0, 8)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            label.setText(t.getColumnName(c));
            return label;
        }
    }

    private static final class TextRenderer extends DefaultTableCellRenderer {
        private final int column;

        TextRenderer(int column) {
            this.column = column;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, "", sel, false, r, c);
            Seat s = (Seat) v;
            setText(switch (column) {
                case 0 -> s.getSeatId();
                case 2 -> Theme.money(s.getPrice());
                default -> s.getCustomer();
            });
            setFont(Theme.font(column == 0 ? Font.BOLD : Font.PLAIN, 13.5f));
            setForeground(column == 0 ? Theme.TEXT : column == 2 ? Theme.TEXT : new Color(0xC3CBE0));
            setBackground(sel ? Theme.CARD_HI : Theme.CARD);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x1B2236)),
                    BorderFactory.createEmptyBorder(0, 18, 0, 8)));
            return this;
        }
    }

    private static final class PillRenderer implements TableCellRenderer {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        private final Pill pill = new Pill("", Theme.STANDARD);

        PillRenderer() {
            panel.setOpaque(true);
            panel.add(pill);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            pill.setType(((Seat) v).getType());
            panel.setBackground(sel ? Theme.CARD_HI : Theme.CARD);
            int pad = (t.getRowHeight() - 26) / 2;
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x1B2236)),
                    BorderFactory.createEmptyBorder(pad - 1, 18, 0, 8)));
            return panel;
        }
    }
}
