import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.plaf.basic.*;
import javax.swing.table.DefaultTableCellRenderer;

/** Palette, fonts and reusable soft-UI (Neumorphic) components. */
final class Theme {
    static final Color BG = new Color(0xE8EDF5), FIELD = new Color(0xF4F6FB),
            PRIMARY = new Color(0x6478D0), SECONDARY = new Color(0x8B9CEB),
            ACCENT = new Color(0x38BFA7), TEXT = new Color(0x263247),
            MUTED = new Color(0x8290A5), SUCCESS = new Color(0x28A879),
            DANGER = new Color(0xE56B78);

    static Font font(int style, int size) { return new Font("Segoe UI", style, size); }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    /** Dark shadow bottom-right, white highlight top-left, then the surface. */
    private static void raised(Graphics2D g, int w, int h, Paint fill) {
        for (int d = 5; d > 0; d--) {
            int x = 8 - d, width = w - 16 + 2 * d, height = h - 16 + 2 * d;
            g.setColor(new Color(140, 156, 185, 22));
            g.fillRoundRect(x + 3, x + 3, width, height, 28, 28);
            g.setColor(new Color(255, 255, 255, 80));
            g.fillRoundRect(x - 3, x - 3, width, height, 28, 28);
        }
        g.setPaint(fill);
        g.fillRoundRect(8, 8, w - 16, h - 16, 24, 24);
    }

    static JPanel card(LayoutManager layout, int padding) {
        JPanel p = new JPanel(layout) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                raised(g2, getWidth(), getHeight(), BG);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        int i = 8 + padding;
        p.setBorder(BorderFactory.createEmptyBorder(i, i, i, i));
        return p;
    }

    /** Sunken rounded holder that gives all inputs the same look. */
    static JPanel well(JComponent c) {
        JComponent target = c instanceof JSpinner s
                ? ((JSpinner.DefaultEditor) s.getEditor()).getTextField() : c;
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(FIELD);
                g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
                g2.setColor(target.isFocusOwner() ? PRIMARY : new Color(0xCDD6E6));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 10));
        for (JComponent x : new JComponent[] {c, target}) {
            x.setBorder(BorderFactory.createEmptyBorder());
            x.setBackground(FIELD);
            x.setForeground(TEXT);
            x.setFont(font(Font.PLAIN, 15));
        }
        target.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { p.repaint(); }
            @Override public void focusLost(FocusEvent e) { p.repaint(); }
        });
        p.add(c);
        return p;
    }

    /** Raised button with hover and pressed states. */
    static JButton button(String text, Color fill, Color fill2, Color textColor, Runnable action) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                ButtonModel m = getModel();
                Color a = fill, z = fill2;
                if (m.isRollover()) { a = lighten(a); z = lighten(z); }
                Paint paint = new GradientPaint(0, 0, a, getWidth(), getHeight(), z);
                if (m.isArmed() && m.isPressed()) {
                    g2.setColor(a.darker());
                    g2.fillRoundRect(9, 9, getWidth() - 18, getHeight() - 18, 24, 24);
                } else {
                    raised(g2, getWidth(), getHeight(), paint);
                }
                if (isFocusOwner()) {
                    g2.setColor(ACCENT);
                    g2.drawRoundRect(10, 10, getWidth() - 21, getHeight() - 21, 20, 20);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(19, 26, 19, 26));
        b.setFont(font(Font.BOLD, 14));
        b.setForeground(textColor);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    private static Color lighten(Color c) {
        return new Color(c.getRed() + (255 - c.getRed()) / 8,
                c.getGreen() + (255 - c.getGreen()) / 8, c.getBlue() + (255 - c.getBlue()) / 8);
    }

    private static JButton arrow(String symbol) {
        JButton b = new JButton(symbol);
        b.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 2));
        b.setContentAreaFilled(false);
        b.setFocusable(false);
        b.setForeground(PRIMARY);
        b.setFont(new Font("Dialog", Font.PLAIN, 9));
        return b;
    }

    static void style(JComboBox<?> combo) {
        combo.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() { return arrow("▼"); }
        });
    }

    static void style(JSpinner spinner) {
        spinner.setUI(new BasicSpinnerUI() {
            @Override protected Component createNextButton() {
                JButton b = arrow("▲");
                installNextButtonListeners(b);
                return b;
            }
            @Override protected Component createPreviousButton() {
                JButton b = arrow("▼");
                installPreviousButtonListeners(b);
                return b;
            }
        });
    }

    static JScrollPane style(JTable table) {
        table.setFont(font(Font.PLAIN, 14));
        table.setForeground(TEXT);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBackground(FIELD);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, false, row, column);
                setHorizontalAlignment(column == 1 ? LEADING : CENTER);
                setBackground(selected ? SECONDARY : row % 2 == 0 ? FIELD : BG);
                setForeground(selected ? Color.WHITE : TEXT);
                return this;
            }
        });
        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setHorizontalAlignment(SwingConstants.CENTER);
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(font(Font.BOLD, 13));
        header.setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setDefaultRenderer(header);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(FIELD);
        scroll.setPreferredSize(new Dimension(600, 240));
        return scroll;
    }
}
