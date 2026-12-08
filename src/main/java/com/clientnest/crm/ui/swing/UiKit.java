package com.clientnest.crm.ui.swing;

import com.clientnest.crm.dao.DataAccessException;
import com.clientnest.crm.service.AccessDeniedException;
import com.clientnest.crm.service.ValidationException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Shared look of the window version: colours, fonts, buttons, cards, tables and error handling. */
final class UiKit {
    static final Color PRIMARY = new Color(0x1F4E79);
    static final Color PRIMARY_DARK = new Color(0x163A5C);
    static final Color ACCENT = new Color(0x2E86DE);
    static final Color BG = new Color(0xF3F5F9);
    static final Color CARD = Color.WHITE;
    static final Color LINE = new Color(0xDDE3EC);
    static final Color TEXT = new Color(0x1E2733);
    static final Color MUTED = new Color(0x6B7785);
    static final Color OK = new Color(0x1E8E5A);
    static final Color DANGER = new Color(0xC0392B);
    static final Color ROW_ALT = new Color(0xF7F9FC);

    static final Font BASE = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font BOLD = BASE.deriveFont(Font.BOLD);
    static final Font TITLE = new Font("Segoe UI", Font.BOLD, 22);
    static final Font BIG = new Font("Segoe UI", Font.BOLD, 26);

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    private UiKit() { }

    static void installLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo i : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(i.getName())) { UIManager.setLookAndFeel(i.getClassName()); break; }
            }
        } catch (Exception ignored) { /* the default look is fine too */ }
        UIManager.put("control", BG);
        UIManager.put("nimbusBase", PRIMARY);
        UIManager.put("nimbusFocus", ACCENT);
        UIManager.put("nimbusSelectionBackground", ACCENT);
        UIManager.put("defaultFont", BASE);
        UIManager.put("Table.alternateRowColor", ROW_ALT);
    }

    static String money(BigDecimal v) { return v == null ? "" : MONEY.format(v); }
    static String date(LocalDate d) { return d == null ? "" : d.format(DATE); }
    static String time(LocalDateTime t) { return t == null ? "" : t.format(TIME); }

    /** Runs an action and shows service errors as friendly messages instead of crashing. */
    static boolean run(Component parent, Runnable action) {
        try {
            action.run();
            return true;
        } catch (ValidationException | AccessDeniedException e) {
            warn(parent, e.getMessage());
        } catch (DataAccessException e) {
            error(parent, "Database error: " + e.getMessage());
        } catch (RuntimeException e) {
            error(parent, "Unexpected error: " + e);
        }
        return false;
    }

    static void warn(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "ClientNest CRM", JOptionPane.INFORMATION_MESSAGE);
    }

    static JButton button(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = !isEnabled() ? LINE : getModel().isPressed() ? bg.darker() : getModel().isRollover() ? bg.brighter() : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setForeground(Color.WHITE);
        b.setFont(BOLD);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        return b;
    }

    static JButton primary(String text) { return button(text, ACCENT); }
    static JButton secondary(String text) { return button(text, new Color(0x5D6D7E)); }
    static JButton danger(String text) { return button(text, DANGER); }

    static JLabel label(String text, Font f, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    static JPanel card() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    /** Small statistic tile: big value with a caption under it. */
    static JPanel stat(String value, String caption, Color color) {
        JPanel p = card();
        p.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.weightx = 1;
        p.add(label(value, BIG, color), g);
        g.gridy = 1;
        p.add(label(caption, BASE, MUTED), g);
        p.setPreferredSize(new Dimension(180, 92));
        return p;
    }

    static JPanel row(Component... items) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        for (Component c : items) p.add(c);
        return p;
    }

    /** Two-column form "label : value" used for profile pages. */
    static JPanel details(String[][] rows) {
        JPanel p = card();
        p.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 18);
        g.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < rows.length; i++) {
            g.gridy = i;
            g.gridx = 0;
            g.weightx = 0;
            p.add(label(rows[i][0], BASE, MUTED), g);
            g.gridx = 1;
            g.weightx = 1;
            p.add(label(rows[i][1] == null || rows[i][1].isEmpty() ? "—" : rows[i][1], BOLD, TEXT), g);
        }
        return p;
    }

    /** Tabs with the light page colour behind the tab strip. */
    static void styleTabs(javax.swing.JTabbedPane tabs) {
        tabs.setFont(BOLD);
        tabs.setOpaque(true);
        tabs.setBackground(BG);
    }

    static JComponent page(JComponent content) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(16, 18, 16, 18));
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    /** A read-only table backed by a list; each column is a function of a row object. */
    static final class ListModel<T> extends AbstractTableModel {
        private final String[] names;
        private final List<Function<T, Object>> cols;
        private List<T> rows = new java.util.ArrayList<>();

        ListModel(String[] names, List<Function<T, Object>> cols) {
            this.names = names;
            this.cols = cols;
        }

        void setRows(List<T> rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        T get(int row) { return rows.get(row); }
        List<T> rows() { return rows; }
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return names.length; }
        @Override public String getColumnName(int c) { return names[c]; }
        @Override public Object getValueAt(int r, int c) { return cols.get(c).apply(rows.get(r)); }
    }

    static JTable table(AbstractTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(30);
        t.setFont(BASE);
        t.setShowVerticalLines(false);
        t.setGridColor(LINE);
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        JTableHeader h = t.getTableHeader();
        h.setFont(BOLD);
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(10, 34));
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean f, int row, int col) {
                Component c = super.getTableCellRendererComponent(tb, v, sel, f, row, col);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                setHorizontalAlignment(v instanceof Number || (v instanceof String && ((String) v).matches("[-\\d,.%/ ]+") && !((String) v).isEmpty())
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                return c;
            }
        };
        t.setDefaultRenderer(Object.class, r);
        t.setDefaultRenderer(Number.class, r);
        for (int i = 0; i < model.getColumnCount(); i++) {
            String n = model.getColumnName(i);
            if (n.equals("ID") || n.equals("Rank") || n.equals("Plan") || n.equals("Credit")) {
                t.getColumnModel().getColumn(i).setPreferredWidth(60);
                t.getColumnModel().getColumn(i).setMaxWidth(80);
            }
        }
        return t;
    }

    static JScrollPane scroll(JTable t) {
        JScrollPane s = new JScrollPane(t);
        s.setBorder(BorderFactory.createLineBorder(LINE));
        s.getViewport().setBackground(Color.WHITE);
        return s;
    }
}
