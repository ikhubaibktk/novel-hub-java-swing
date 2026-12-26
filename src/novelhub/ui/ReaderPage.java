package novelhub.ui;

import novelhub.model.Novel;
import novelhub.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

/** Reading screen. Remembers the chapter, the scroll position and the text size. */
public class ReaderPage extends Page {
    private final Novel novel;
    private final JTextArea text = new JTextArea();
    private final JScrollPane scroll;
    private final JComboBox<String> chapters = new JComboBox<>();
    private final JButton previous;
    private final JButton next;
    private final JLabel position = Widgets.label(" ", Theme.font(12), Theme.MUTED);
    private int chapter;
    private double restoreTo;

    public ReaderPage(App app, Novel novel, int startChapter, double startScroll) {
        super(app);
        this.novel = novel;
        chapter = Math.max(0, Math.min(startChapter, novel.getChapterCount() - 1));
        restoreTo = startScroll;

        JPanel heading = new JPanel(new BorderLayout(12, 0));
        heading.setBackground(Theme.CARD);
        heading.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        heading.add(Widgets.button("Back", Theme.BLUE, e -> app.back()), BorderLayout.WEST);
        JLabel title = Widgets.label(novel.getTitle().toUpperCase(), Theme.bold(20), Theme.TEXT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setMinimumSize(new Dimension(0, 0));
        heading.add(title, BorderLayout.CENTER);
        heading.add(Widgets.row(Widgets.button("A-", Theme.GREY, e -> resize(-1)),
                Widgets.button("A+", Theme.GREY, e -> resize(1))), BorderLayout.EAST);

        previous = Widgets.button("Previous", Theme.GREY, e -> go(chapter - 1));
        next = Widgets.button("Next Chapter", Theme.GREEN, e -> {
            markRead();
            go(chapter + 1);
        });
        for (int i = 0; i < novel.getChapterCount(); i++)
            chapters.addItem((i + 1) + ". " + novel.getChapterTitles().get(i));
        chapters.setPreferredSize(new Dimension(320, 34));
        chapters.addActionListener(e -> {
            if (chapters.getSelectedIndex() != chapter) go(chapters.getSelectedIndex());
        });
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BAR);
        bar.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        bar.add(Widgets.row(previous, next), BorderLayout.WEST);
        bar.add(chapters, BorderLayout.EAST);

        JPanel top = Widgets.panel(new GridLayout(0, 1));
        top.add(heading);
        top.add(bar);
        add(top, BorderLayout.NORTH);

        text.setEditable(false);
        text.setFocusable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setBackground(Theme.BG);
        text.setForeground(new Color(230, 230, 230));
        text.setFont(new Font(Font.SERIF, Font.PLAIN, app.user().getFontSize()));
        scroll = Widgets.scroll(text);
        add(scroll, BorderLayout.CENTER);
        position.setHorizontalAlignment(SwingConstants.RIGHT);
        position.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 22));
        add(position, BorderLayout.SOUTH);

        // Keep a comfortable column width however wide the window is.
        scroll.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int side = Math.max(30, (scroll.getWidth() - 760) / 2);
                text.setMargin(new Insets(22, side, 40, side));
            }
        });
        scroll.getVerticalScrollBar().addAdjustmentListener(e -> updatePosition());

        key("LEFT", () -> go(chapter - 1));
        key("RIGHT", () -> {
            if (chapter < novel.getChapterCount() - 1) {
                markRead();
                go(chapter + 1);
            }
        });
        key("UP", () -> move(-60));
        key("DOWN", () -> move(60));
        key("SPACE", () -> move(scroll.getViewport().getHeight() - 60));
        key("ESCAPE", app::back);
        load();
    }

    private void key(String stroke, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(stroke), stroke);
        getActionMap().put(stroke, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void move(int pixels) {
        JScrollBar bar = scroll.getVerticalScrollBar();
        bar.setValue(bar.getValue() + pixels);
    }

    private double scrolled() {
        JScrollBar bar = scroll.getVerticalScrollBar();
        int range = bar.getMaximum() - bar.getVisibleAmount();
        return range <= 0 ? 0 : (double) bar.getValue() / range;
    }

    private void updatePosition() {
        position.setText("Chapter " + (chapter + 1) + " of " + novel.getChapterCount() + "   |   "
                + Math.round(scrolled() * 100) + "%   |   Arrow keys: scroll and change chapter");
        if (restoreTo == 0 && scrolled() > 0.97) markRead();
    }

    private void markRead() {
        app.user().markFinished(novel.getId(), chapter);
    }

    private void go(int target) {
        if (target < 0 || target >= novel.getChapterCount()) return;
        chapter = target;
        restoreTo = 0;
        load();
        save();
    }

    private void load() {
        try {
            text.setText(app.novels().readChapter(novel, chapter));
        } catch (IOException e) {
            text.setText("Could not open this chapter: " + e.getMessage());
        }
        text.setCaretPosition(0);
        chapters.setSelectedIndex(chapter);
        previous.setEnabled(chapter > 0);
        next.setEnabled(chapter < novel.getChapterCount() - 1);
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
        updatePosition();
    }

    private void resize(int step) {
        double at = scrolled();
        User user = app.user();
        user.setFontSize(user.getFontSize() + step);
        text.setFont(text.getFont().deriveFont((float) user.getFontSize()));
        app.saveUser();
        SwingUtilities.invokeLater(() -> scrollTo(at));
    }

    private void scrollTo(double fraction) {
        scroll.validate();
        JScrollBar bar = scroll.getVerticalScrollBar();
        bar.setValue((int) Math.round(fraction * (bar.getMaximum() - bar.getVisibleAmount())));
    }

    @Override
    public void onShow() {
        double target = restoreTo;
        // Queued twice so the text has been wrapped at its final width first.
        SwingUtilities.invokeLater(() -> SwingUtilities.invokeLater(() -> {
            scrollTo(target);
            restoreTo = 0;
        }));
        save();
    }

    private void save() {
        app.user().setProgress(novel.getId(), chapter, restoreTo > 0 ? restoreTo : scrolled());
        app.saveUser();
    }

    @Override
    public void onLeave() {
        save();
    }
}
