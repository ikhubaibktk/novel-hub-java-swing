package novelhub.ui;

import novelhub.model.Novel;
import novelhub.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class ProfilePage extends Page {
    public ProfilePage(App app) {
        super(app);
        User user = app.user();
        Widgets.Column body = scrollingColumn();

        JPanel names = Widgets.panel(new GridLayout(0, 1, 0, 6));
        names.add(Widgets.label("Username: " + user.getUsername(), Theme.bold(28), Theme.TEXT));
        names.add(Widgets.label("Account Type: " + user.getAccountType(), Theme.font(20), Theme.MUTED));
        JPanel head = Widgets.row(new JLabel(Art.icon(Art.Glyph.USER, 150, Theme.TEXT)),
                Box.createHorizontalStrut(24), names);
        body.put(head, 34);

        body.put(Widgets.label("Rank : " + user.getRank(), Theme.bold(24), Theme.BRONZE), 8);
        int target = user.getNextRankPoints();
        JProgressBar bar = Widgets.progressBar(target < 0 ? 1 : user.getPoints(), target < 0 ? 1 : target);
        bar.setForeground(Theme.BRONZE);
        bar.setMaximumSize(new Dimension(360, 8));
        body.put(bar, 6);
        String hint = target < 0 ? "Top rank reached"
                : user.getPoints() + " / " + target + " points to the next rank";
        hint += user.canPublish() ? "  (read a chapter = 1, publish a chapter = 5)" : "  (read a chapter = 1)";
        body.put(Widgets.label(hint, Theme.font(13), Theme.MUTED), 28);

        body.put(Widgets.label("Chapters finished: " + user.getFinishedChapters().size() + "      Novels started: "
                + user.getProgress().size() + "      Favorites: " + user.getFavorites().size(),
                Theme.font(15), Theme.TEXT), 30);

        if (user.canPublish()) {
            body.put(Widgets.row(
                    Widgets.button("View Owned Novels", Theme.BLUE, e -> app.open(() -> new OwnedPage(app))),
                    Widgets.button("Publish New Novel", Theme.GREEN,
                            e -> app.open(() -> new EditorPage(app, null)))), 10);
        }
    }

    @Override
    public Art.Glyph tab() {
        return Art.Glyph.USER;
    }

    /** "My Owned Novels" screen for authors. */
    static class OwnedPage extends Page {
        OwnedPage(App app) {
            super(app);
            Widgets.Column body = scrollingColumn();
            body.put(Widgets.row(Widgets.button("Back", Theme.BLUE, e -> app.back()),
                    Widgets.label("My Owned Novels", Theme.bold(28), Theme.TEXT)), 18);
            List<Novel> owned = app.novels().findAll().stream()
                    .filter(n -> n.isOwnedBy(app.user())).collect(Collectors.toList());
            JPanel list = Widgets.panel(new Widgets.WrapLayout(18));
            for (Novel n : owned) {
                JPanel card = Widgets.panel(new BorderLayout(0, 8));
                card.add(new JLabel(app.coverIcon(n, 170, 246)), BorderLayout.NORTH);
                JLabel title = Widgets.label(n.getTitle(), Theme.bold(14), Theme.TEXT);
                title.setPreferredSize(new Dimension(170, 20));
                card.add(title, BorderLayout.CENTER);
                card.add(Widgets.button("Edit", Theme.BLUE, e -> app.open(() -> new EditorPage(app, n))),
                        BorderLayout.SOUTH);
                list.add(card);
            }
            if (owned.isEmpty())
                list.add(Widgets.label("You have not published a novel yet.", Theme.font(15), Theme.MUTED));
            body.put(list, 20);
            body.put(Widgets.row(Widgets.button("Publish New Novel", Theme.GREEN,
                    e -> app.open(() -> new EditorPage(app, null)))), 0);
        }

        @Override
        public Art.Glyph tab() {
            return Art.Glyph.USER;
        }
    }
}
