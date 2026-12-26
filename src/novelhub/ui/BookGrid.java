package novelhub.ui;

import novelhub.model.Novel;
import novelhub.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** A wrapping grid of book cards, used by several screens. */
public class BookGrid extends JPanel {
    private final App app;

    public BookGrid(App app, List<Novel> novels, String emptyMessage) {
        this.app = app;
        setOpaque(false);
        setAlignmentX(LEFT_ALIGNMENT);
        show(novels, emptyMessage);
    }

    public void show(List<Novel> novels, String emptyMessage) {
        removeAll();
        setLayout(new Widgets.WrapLayout(18));
        for (Novel n : novels) add(card(n));
        if (novels.isEmpty()) add(Widgets.label(emptyMessage, Theme.font(15), Theme.MUTED));
        revalidate();
        repaint();
    }

    private JComponent card(Novel novel) {
        User user = app.user();
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.BG);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JLabel cover = new JLabel(app.coverIcon(novel, 170, 246));
        cover.setToolTipText("Details: " + novel.getTitle());
        cover.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cover.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                app.open(() -> app.details(novel));
            }
        });

        JLabel title = Widgets.label(novel.getTitle(), Theme.bold(14), Theme.TEXT);
        JLabel author = Widgets.label(novel.getAuthor(), Theme.font(12), Theme.MUTED);
        for (JLabel l : new JLabel[]{title, author}) {
            l.setMaximumSize(new Dimension(170, 20));
            l.setPreferredSize(new Dimension(170, 20));
        }

        boolean started = user.getProgress(novel.getId()) != null;
        JButton read = Widgets.button(started ? "Continue Reading" : "Read Now",
                started ? Theme.BLUE : Theme.GREEN, e -> app.read(novel));
        read.setEnabled(novel.getChapterCount() > 0);
        read.setMaximumSize(new Dimension(170, 36));
        JProgressBar bar = Widgets.progressBar(user.finishedCount(novel.getId()), novel.getChapterCount());
        bar.setMaximumSize(new Dimension(170, 5));

        for (JComponent c : new JComponent[]{cover, title, author, bar, read}) c.setAlignmentX(LEFT_ALIGNMENT);
        card.add(cover);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(author);
        card.add(Box.createVerticalStrut(6));
        card.add(bar);
        card.add(Box.createVerticalStrut(8));
        card.add(read);
        return card;
    }
}
