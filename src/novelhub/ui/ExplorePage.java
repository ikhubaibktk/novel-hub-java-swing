package novelhub.ui;

import novelhub.model.Novel;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/** Search by name and by tags. Results update as you type or click, and both filters combine. */
public class ExplorePage extends Page {
    private static final int MAX_TAGS = 4;
    // Remembered so that "Back" from a book returns to the same filters.
    private static final Set<String> selected = new LinkedHashSet<>();
    private static String lastQuery = "";

    private final JTextField search;
    private final JLabel status = Widgets.label(" ", Theme.font(14), Theme.MUTED);
    private final BookGrid grid;
    private final List<JToggleButton> chips = new ArrayList<>();

    public ExplorePage(App app) {
        super(app);
        Widgets.Column body = scrollingColumn();
        search = Widgets.searchField("Search by name or author...", this::apply);
        search.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        grid = new BookGrid(app, Collections.emptyList(), "");

        body.put(Widgets.label("Explore Novels", Theme.bold(28), Theme.TEXT), 12);
        body.put(search, 12);

        JPanel tags = Widgets.panel(new Widgets.WrapLayout(8));
        Set<String> all = new TreeSet<>();
        for (Novel n : app.novels().findAll()) all.addAll(n.getTags());
        selected.retainAll(all);
        for (String tag : all) tags.add(chip(tag));
        body.put(tags, 10);

        JButton clear = Widgets.button("Clear Filters", Theme.GREY, e -> {
            selected.clear();
            for (JToggleButton c : chips) c.setSelected(false);
            search.setText("");
            apply();
        });
        body.put(Widgets.row(clear, status), 16);
        body.put(grid, 10);
        search.setText(lastQuery);
        apply();
    }

    private JToggleButton chip(String tag) {
        String text = tag.equals("scifi") ? "SciFi" : Character.toUpperCase(tag.charAt(0)) + tag.substring(1);
        JToggleButton b = new JToggleButton(text, selected.contains(tag)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Widgets.smooth(g);
                g2.setColor(isSelected() ? Theme.BLUE : getModel().isRollover() ? Theme.BAR : Theme.BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(isSelected() ? Theme.BLUE : Theme.GREY);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setForeground(Theme.TEXT);
        b.setFont(Theme.bold(13));
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        b.addActionListener(e -> {
            if (!b.isSelected()) selected.remove(tag);
            else if (selected.size() < MAX_TAGS) selected.add(tag);
            else b.setSelected(false);
            apply();
        });
        chips.add(b);
        return b;
    }

    private void apply() {
        lastQuery = search.getText();
        List<Novel> found = app.novels().findAll().stream()
                .filter(n -> n.matches(search.getText()) && n.getTags().containsAll(selected))
                .collect(Collectors.toList());
        status.setText(found.size() + (found.size() == 1 ? " novel" : " novels") + "  |  "
                + selected.size() + " of " + MAX_TAGS + " tags selected");
        grid.show(found, "No novel has all of these. Try removing a tag.");
    }

    @Override
    public Art.Glyph tab() {
        return Art.Glyph.SEARCH;
    }

    @Override
    public void onShow() {
        search.requestFocusInWindow();
    }
}
