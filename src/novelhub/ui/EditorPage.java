package novelhub.ui;

import novelhub.model.Author;
import novelhub.model.Novel;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

/** Authors create and edit their novels here, one chapter at a time. */
public class EditorPage extends Page {
    private Novel novel; // null until a new novel is first saved
    private final JTextField title = Widgets.style(new JTextField());
    private final JTextField tags = Widgets.style(new JTextField());
    private final JTextField chapterTitle = Widgets.style(new JTextField());
    private final JTextArea content = Widgets.style(new JTextArea());
    private final JComboBox<String> chapters = new JComboBox<>();
    private int chapter;
    private String saved = "";
    private boolean loading;

    public EditorPage(App app, Novel existing) {
        super(app);
        novel = existing;
        content.setLineWrap(true);
        content.setWrapStyleWord(true);

        JPanel top = Widgets.panel(new GridBagLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 34, 8, 34));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 0, 3, 8);
        field(top, c, 0, "Novel title", title);
        field(top, c, 1, "Tags (comma separated)", tags);
        field(top, c, 2, "Chapter", chapters);
        field(top, c, 3, "Chapter title", chapterTitle);
        add(top, BorderLayout.NORTH);

        JScrollPane area = Widgets.scroll(content);
        area.setBorder(BorderFactory.createEmptyBorder(0, 34, 0, 34));
        area.setBackground(Theme.BG);
        add(area, BorderLayout.CENTER);

        JPanel buttons = Widgets.row(
                Widgets.button("Back", Theme.BLUE, e -> app.back()),
                Widgets.button("Save", Theme.GREEN, e -> save()),
                Widgets.button("New Chapter", Theme.GREY, e -> newChapter()),
                Widgets.button("Delete Chapter", Theme.RED, e -> deleteChapter()),
                Widgets.button("Delete Novel", Theme.RED, e -> deleteNovel()));
        buttons.setBorder(BorderFactory.createEmptyBorder(10, 34, 8, 34));
        add(buttons, BorderLayout.SOUTH);

        if (novel != null) {
            title.setText(novel.getTitle());
            tags.setText(String.join(", ", novel.getTags()));
        }
        chapters.addActionListener(e -> {
            int i = chapters.getSelectedIndex();
            if (loading || i < 0 || i == chapter) return;
            if (canLeave()) showChapter(i);
            else showChapter(chapter, false);
        });
        showChapter(0);
    }

    private void field(JPanel panel, GridBagConstraints c, int row, String name, JComponent input) {
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        panel.add(Widgets.label(name, Theme.font(14), Theme.MUTED), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(input, c);
    }

    private int count() {
        return novel == null ? 0 : novel.getChapterCount();
    }

    private String snapshot() {
        return title.getText() + "\u0000" + tags.getText() + "\u0000" + chapterTitle.getText() + "\u0000"
                + content.getText();
    }

    private void showChapter(int index) {
        showChapter(index, true);
    }

    /** With reload false only the drop-down is put back; the typed text is kept. */
    private void showChapter(int index, boolean reload) {
        loading = true;
        chapter = index;
        chapters.removeAllItems();
        for (int i = 0; i < count(); i++) chapters.addItem((i + 1) + ". " + novel.getChapterTitles().get(i));
        if (index >= count()) chapters.addItem((index + 1) + ". (new chapter)");
        chapters.setSelectedIndex(index);
        if (reload) {
            try {
                boolean exists = index < count();
                chapterTitle.setText(exists ? novel.getChapterTitles().get(index) : "");
                content.setText(exists ? app.novels().readChapter(novel, index) : "");
                content.setCaretPosition(0);
            } catch (IOException e) {
                app.error("Could not open the chapter: " + e.getMessage());
            }
            saved = snapshot();
        }
        loading = false;
    }

    private boolean save() {
        if (title.getText().trim().isEmpty() || chapterTitle.getText().trim().isEmpty()
                || content.getText().trim().isEmpty()) {
            app.error("Please fill in the novel title, chapter title and chapter text.");
            return false;
        }
        try {
            String name = app.user().getUsername();
            if (novel == null) novel = app.novels().create(title.getText().trim(), name, tags.getText(), name);
            novel.setTitle(title.getText().trim());
            novel.setTags(tags.getText());
            app.novels().saveDetails(novel);
            boolean isNew = chapter == novel.getChapterCount();
            app.novels().saveChapter(novel, chapter, chapterTitle.getText(), content.getText());
            if (isNew && app.user() instanceof Author) {
                Author author = (Author) app.user();
                author.setPublishedChapters(author.getPublishedChapters() + 1);
                app.saveUser();
            }
            showChapter(chapter);
            app.info("Saved.");
            return true;
        } catch (IOException e) {
            app.error("Could not save: " + e.getMessage());
            return false;
        }
    }

    private void newChapter() {
        if (novel == null || chapter == count()) {
            app.error("Save this chapter first.");
        } else if (canLeave()) {
            showChapter(count());
        }
    }

    private void deleteChapter() {
        if (chapter >= count() || !app.confirm("Delete this chapter permanently?")) return;
        try {
            app.novels().deleteChapter(novel, chapter);
            showChapter(Math.max(0, chapter - 1));
        } catch (IOException e) {
            app.error("Could not delete: " + e.getMessage());
        }
    }

    private void deleteNovel() {
        if (novel == null || !app.confirm("Delete \"" + novel.getTitle() + "\" and all its chapters?")) return;
        try {
            app.novels().delete(novel);
            app.user().forget(novel.getId());
            app.saveUser();
            saved = snapshot();
            app.home(new ProfilePage(app));
        } catch (IOException e) {
            app.error("Could not delete: " + e.getMessage());
        }
    }

    @Override
    public boolean canLeave() {
        if (snapshot().equals(saved)) return true;
        boolean discard = app.confirm("Discard your unsaved changes?");
        if (discard) saved = snapshot();
        return discard;
    }
}
