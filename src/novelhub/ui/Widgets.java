package novelhub.ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ActionListener;

/** Factory methods and small custom components shared by all screens. */
public final class Widgets {
    private Widgets() { }

    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    public static JButton button(String text, Color color, ActionListener action) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                Color c = getBackground();
                if (!isEnabled()) c = c.darker().darker();
                else if (getModel().isPressed()) c = c.darker();
                else if (getModel().isRollover()) c = c.brighter();
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                if (isFocusOwner()) {
                    g2.setColor(Theme.TEXT);
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setBackground(color);
        b.setForeground(Theme.TEXT);
        b.setFont(Theme.bold(14));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setOpaque(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (action != null) b.addActionListener(action);
        return b;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.putClientProperty("html.disable", Boolean.TRUE); // titles are data, not markup
        l.setFont(font);
        l.setForeground(color);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static <T extends JTextComponent> T style(T field) {
        field.setBackground(Theme.INPUT);
        field.setForeground(Color.BLACK);
        field.setCaretColor(Color.BLACK);
        field.setFont(Theme.font(16));
        field.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return field;
    }

    /** A text field that shows a grey hint while it is empty. */
    public static JTextField searchField(String hint, Runnable onChange) {
        JTextField f = new JTextField(24) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (!getText().isEmpty()) return;
                Graphics2D g2 = smooth(g);
                g2.setColor(Theme.GREY);
                g2.setFont(getFont());
                g2.drawString(hint, getInsets().left, getBaseline(getWidth(), getHeight()));
                g2.dispose();
            }
        };
        style(f).getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { onChange.run(); }
            public void removeUpdate(DocumentEvent e) { onChange.run(); }
            public void changedUpdate(DocumentEvent e) { onChange.run(); }
        });
        return f;
    }

    public static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    public static JPanel row(Component... items) {
        JPanel p = panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        for (int i = 0; i < items.length; i++) {
            if (i > 0) p.add(Box.createHorizontalStrut(10));
            p.add(items[i]);
        }
        return p;
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane s = new JScrollPane(view, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        s.setBorder(null);
        s.getViewport().setBackground(Theme.BG);
        s.getVerticalScrollBar().setUnitIncrement(18);
        s.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        s.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = Theme.GREY;
                trackColor = Theme.BG;
            }

            @Override
            protected JButton createDecreaseButton(int o) { return none(); }

            @Override
            protected JButton createIncreaseButton(int o) { return none(); }

            private JButton none() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
        });
        return s;
    }

    public static JProgressBar progressBar(int value, int max) {
        JProgressBar bar = new JProgressBar(0, Math.max(1, max));
        bar.setValue(value);
        bar.setBorderPainted(false);
        bar.setBackground(Theme.BORDER);
        bar.setForeground(Theme.GREEN);
        bar.setPreferredSize(new Dimension(100, 5));
        return bar;
    }

    /** A vertically scrolling column that always matches the window width. */
    public static class Column extends JPanel implements Scrollable {
        public Column() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(Theme.BG);
            setBorder(BorderFactory.createEmptyBorder(14, 34, 24, 34));
        }

        public <T extends JComponent> T put(T c, int gapBelow) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(c);
            add(Box.createVerticalStrut(gapBelow));
            return c;
        }

        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 40; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** Lays items left to right and wraps them, so the grid follows the window size. */
    public static class WrapLayout implements LayoutManager {
        private final int gap;

        public WrapLayout(int gap) { this.gap = gap; }

        private int arrange(Container c, boolean apply) {
            int width = c.getWidth();
            if (width == 0 && c.getParent() != null) width = c.getParent().getWidth() - 70;
            if (width <= 0) width = 800;
            int x = 0, y = 0, rowHeight = 0;
            for (Component child : c.getComponents()) {
                Dimension d = child.getPreferredSize();
                if (x > 0 && x + d.width > width) {
                    x = 0;
                    y += rowHeight + gap;
                    rowHeight = 0;
                }
                if (apply) child.setBounds(x, y, d.width, d.height);
                x += d.width + gap;
                rowHeight = Math.max(rowHeight, d.height);
            }
            return y + rowHeight;
        }

        public Dimension preferredLayoutSize(Container c) { return new Dimension(200, arrange(c, false)); }
        public Dimension minimumLayoutSize(Container c) { return preferredLayoutSize(c); }

        public void layoutContainer(Container c) {
            int needed = arrange(c, true);
            if (needed != c.getHeight()) c.revalidate();
        }

        public void addLayoutComponent(String name, Component c) { }
        public void removeLayoutComponent(Component c) { }
    }
}
