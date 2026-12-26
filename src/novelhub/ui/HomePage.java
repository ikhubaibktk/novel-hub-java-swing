package novelhub.ui;

import novelhub.model.Novel;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class HomePage extends Page {
    private final Widgets.Column body = new Widgets.Column();
    private final JTextField search = Widgets.searchField("Search title or author...", this::fill);

    public HomePage(App app) {
        super(app);
        JPanel top = Widgets.panel(new BorderLayout(16, 0));
        top.setBorder(BorderFactory.createEmptyBorder(6, 34, 4, 44));
        top.add(Widgets.label("Welcome, " + app.user().getUsername(), Theme.bold(24), Theme.TEXT), BorderLayout.WEST);
        search.setPreferredSize(new Dimension(340, 38));
        top.add(search, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        add(Widgets.scroll(body), BorderLayout.CENTER);
        fill();
    }

    @Override
    public Art.Glyph tab() {
        return Art.Glyph.HOME;
    }

    private void section(String title, List<Novel> novels, String empty) {
        body.put(Widgets.label(title, Theme.bold(18), Theme.TEXT), 12);
        body.put(new BookGrid(app, novels, empty), 24);
    }

    private void fill() {
        body.removeAll();
        List<Novel> all = app.novels().findAll();
        String query = search.getText().trim();
        if (!query.isEmpty()) {
            section("Search results", all.stream().filter(n -> n.matches(query)).collect(Collectors.toList()),
                    "No novel matches \"" + query + "\".");
        } else {
            section("Recommended For You", recommended(all, 4), "You have started every novel!");
            section("All Novels (" + all.size() + ")", all, "No novels yet.");
        }
        body.revalidate();
        body.repaint();
    }

    /** Unread novels that share the most tags with what the user reads and favourites. */
    private List<Novel> recommended(List<Novel> all, int limit) {
        Map<String, Integer> taste = new HashMap<>();
        Set<String> liked = new HashSet<>(app.user().getFavorites());
        liked.addAll(app.user().getProgress().keySet());
        for (String id : liked) {
            Novel n = app.novels().findById(id);
            if (n != null) for (String t : n.getTags()) taste.merge(t, 1, Integer::sum);
        }
        List<Novel> unread = all.stream().filter(n -> !liked.contains(n.getId())).collect(Collectors.toList());
        Collections.shuffle(unread, new Random(app.user().getUsername().hashCode()));
        unread.sort(Comparator.comparingInt(
                (Novel n) -> n.getTags().stream().mapToInt(t -> taste.getOrDefault(t, 0)).sum()).reversed());
        return unread.subList(0, Math.min(limit, unread.size()));
    }
}
