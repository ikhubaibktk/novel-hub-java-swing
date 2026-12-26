package novelhub.ui;

import novelhub.model.Novel;
import novelhub.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Cover, tags and chapter list for one novel. */
public class DetailsPage extends Page {
    public DetailsPage(App app, Novel novel) {
        super(app);
        User user = app.user();
        Widgets.Column body = scrollingColumn();
        body.put(Widgets.row(Widgets.button("Back", Theme.BLUE, e -> app.back())), 16);

        Widgets.Column info = new Widgets.Column();
        info.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 0));
        JTextArea title = new JTextArea(novel.getTitle()) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        title.setLineWrap(true);
        title.setWrapStyleWord(true);
        title.setEditable(false);
        title.setFocusable(false);
        title.setOpaque(false);
        title.setForeground(Theme.TEXT);
        title.setFont(Theme.bold(28));
        info.put(title, 4);
        info.put(Widgets.label("by " + novel.getAuthor(), Theme.font(17), Theme.MUTED), 10);
        JLabel tags = Widgets.label(String.join("  |  ", novel.getTags()), Theme.font(13), Theme.MUTED);
        info.put(tags, 10);
        info.put(Widgets.label(novel.getChapterCount() + " chapters, " + user.finishedCount(novel.getId())
                + " finished", Theme.font(14), Theme.TEXT), 16);

        boolean started = user.getProgress(novel.getId()) != null;
        JButton read = Widgets.button(started ? "Continue Reading" : "Read Now",
                started ? Theme.BLUE : Theme.GREEN, e -> app.read(novel));
        read.setEnabled(novel.getChapterCount() > 0);
        JButton favorite = Widgets.button("", Theme.GREY, null);
        Runnable text = () -> favorite.setText(
                user.isFavorite(novel.getId()) ? "Remove from Favorites" : "Add to Favorites");
        text.run();
        favorite.addActionListener(e -> {
            user.toggleFavorite(novel.getId());
            app.saveUser();
            text.run();
        });
        JPanel buttons = Widgets.row(read, favorite);
        if (novel.isOwnedBy(user)) {
            buttons.add(Box.createHorizontalStrut(10));
            buttons.add(Widgets.button("Edit", Theme.BLUE, e -> app.open(() -> new EditorPage(app, novel))));
        }
        info.put(buttons, 0);

        JPanel head = Widgets.panel(new BorderLayout());
        JLabel cover = new JLabel(app.coverIcon(novel, 170, 246));
        cover.setVerticalAlignment(SwingConstants.TOP);
        head.add(cover, BorderLayout.WEST);
        head.add(info, BorderLayout.CENTER);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        body.put(head, 22);

        body.put(Widgets.label("Chapters", Theme.bold(18), Theme.TEXT), 8);
        for (int i = 0; i < novel.getChapterCount(); i++) {
            int index = i;
            boolean done = user.getFinishedChapters().contains(novel.getId() + ":" + i);
            JLabel row = Widgets.label((i + 1) + ".  " + novel.getChapterTitles().get(i) + (done ? "   (read)" : ""),
                    Theme.font(15), done ? Theme.MUTED : Theme.TEXT);
            row.setOpaque(true);
            row.setBackground(Theme.CARD);
            row.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            row.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    app.open(() -> new ReaderPage(app, novel, index, 0));
                }

                @Override
                public void mouseEntered(MouseEvent e) { row.setBackground(Theme.BORDER); }

                @Override
                public void mouseExited(MouseEvent e) { row.setBackground(Theme.CARD); }
            });
            body.put(row, 4);
        }
    }
}
