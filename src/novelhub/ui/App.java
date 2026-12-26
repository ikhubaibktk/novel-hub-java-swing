package novelhub.ui;

import novelhub.data.TextNovelRepository;
import novelhub.data.UserRepository;
import novelhub.model.Novel;
import novelhub.model.User;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Supplier;

/** The window: header, current screen, bottom bar, and navigation between screens. */
public class App extends JFrame {
    private final TextNovelRepository novels;
    private final UserRepository users;
    private User user;

    private final JPanel holder = new JPanel(new BorderLayout());
    private final JPanel header = new JPanel(new BorderLayout());
    private final JPanel footer = new JPanel(new GridLayout(1, 4));
    private final Deque<Supplier<Page>> history = new ArrayDeque<>();
    private Page page;

    public App(TextNovelRepository novels, UserRepository users) {
        super("Novel Hub");
        this.novels = novels;
        this.users = users;
        setIconImage(Art.logo(64));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (page != null) {
                    if (!page.canLeave()) return;
                    page.onLeave();
                }
                dispose();
                System.exit(0);
            }
        });
        setMinimumSize(new Dimension(820, 640));
        setSize(1100, 800);
        setLocationRelativeTo(null);

        header.setBackground(Theme.BG);
        header.setBorder(BorderFactory.createEmptyBorder(10, 34, 8, 30));
        JLabel brand = Widgets.label("Novel Hub", Theme.bold(24), Theme.TEXT);
        brand.setIcon(new ImageIcon(Art.logo(48)));
        header.add(brand, BorderLayout.WEST);
        JButton menu = Widgets.button("", Theme.BG, e -> getGlassPane().setVisible(true));
        menu.setIcon(Art.icon(Art.Glyph.MENU, 32, Theme.TEXT));
        menu.setToolTipText("Menu");
        menu.setFocusable(false);
        header.add(menu, BorderLayout.EAST);
        footer.setBackground(Theme.BG);

        holder.setBackground(Theme.BG);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(header, BorderLayout.NORTH);
        root.add(holder, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
        setGlassPane(new Drawer(this));
        logOut();
    }

    public TextNovelRepository novels() { return novels; }
    public UserRepository users() { return users; }
    public User user() { return user; }
    public Page page() { return page; }

    public void signIn(User signedIn) {
        user = signedIn;
        home(new HomePage(this));
    }

    public void logOut() {
        if (page != null) {
            if (!page.canLeave()) return;
            page.onLeave();
        }
        user = null;
        history.clear();
        show(new LoginPage(this));
    }

    /** Goes to a new screen and remembers how to get back to this one. */
    public void open(Supplier<Page> next) {
        if (!page.canLeave()) return;
        page.onLeave();
        history.push(rebuilder(page));
        show(next.get());
    }

    public void back() {
        if (history.isEmpty() || !page.canLeave()) return;
        page.onLeave();
        show(history.pop().get());
    }

    /** Jumps to a top-level screen and forgets the history. */
    public void home(Page target) {
        if (page != null) {
            if (!page.canLeave()) return;
            page.onLeave();
        }
        history.clear();
        show(target);
    }

    /** Screens are rebuilt on Back, so they always show current data. */
    private Supplier<Page> rebuilder(Page old) {
        if (old instanceof LibraryPage) return () -> new LibraryPage(this);
        if (old instanceof ExplorePage) return () -> new ExplorePage(this);
        if (old instanceof ProfilePage) return () -> new ProfilePage(this);
        if (old instanceof ProfilePage.OwnedPage) return () -> new ProfilePage.OwnedPage(this);
        if (old instanceof DetailsPage) {
            Novel n = detailsNovel;
            return () -> details(n);
        }
        return () -> new HomePage(this);
    }

    private Novel detailsNovel;

    DetailsPage details(Novel novel) {
        detailsNovel = novel;
        return new DetailsPage(this, novel);
    }

    /** Opens a novel where the user left off. */
    public void read(Novel novel) {
        User.Progress p = user.getProgress(novel.getId());
        open(() -> new ReaderPage(this, novel, p == null ? 0 : p.chapter, p == null ? 0 : p.scroll));
    }

    private void show(Page next) {
        page = next;
        getRootPane().setDefaultButton(null);
        holder.removeAll();
        holder.add(next, BorderLayout.CENTER);
        header.setVisible(user != null);
        footer.setVisible(user != null);
        buildFooter(next.tab());
        revalidate();
        repaint();
        SwingUtilities.invokeLater(next::onShow);
    }

    private void buildFooter(Art.Glyph active) {
        footer.removeAll();
        if (user == null) return;
        tab(Art.Glyph.HOME, "Home", active, () -> new HomePage(this));
        tab(Art.Glyph.STAR, "Library", active, () -> new LibraryPage(this));
        tab(Art.Glyph.SEARCH, "Explore", active, () -> new ExplorePage(this));
        tab(Art.Glyph.USER, "Profile", active, () -> new ProfilePage(this));
    }

    private void tab(Art.Glyph glyph, String name, Art.Glyph active, Supplier<Page> target) {
        Color color = glyph == active ? Theme.GREEN : Theme.TEXT;
        JButton b = Widgets.button(name, Theme.BG, e -> home(target.get()));
        b.setIcon(Art.icon(glyph, 28, color));
        b.setForeground(color);
        b.setFont(Theme.font(12));
        b.setVerticalTextPosition(SwingConstants.BOTTOM);
        b.setHorizontalTextPosition(SwingConstants.CENTER);
        footer.add(b);
    }

    Icon coverIcon(Novel novel, int w, int h) {
        Image image = Art.cover(novel, novels.findCover(novel), w, h);
        return new Icon() {
            public int getIconWidth() { return w; }
            public int getIconHeight() { return h; }

            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = Widgets.smooth(g);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(image, x, y, w, h, c);
                g2.dispose();
            }
        };
    }

    public void saveUser() {
        try {
            users.save(user);
        } catch (IOException e) {
            error("Could not save your progress: " + e.getMessage());
        }
    }

    void importNovel() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text files", "txt"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String name = chooser.getSelectedFile().getName().replaceAll("(?i)\\.txt$", "");
        JTextField title = new JTextField(name);
        JTextField author = new JTextField(user.getUsername());
        JTextField tags = new JTextField();
        Object[] form = {"Title", title, "Author", author, "Tags (comma separated)", tags};
        if (JOptionPane.showConfirmDialog(this, form, "Import novel", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION || title.getText().trim().isEmpty()) return;
        try {
            Novel novel = Importer.importFile(novels, chooser.getSelectedFile().toPath(), title.getText().trim(),
                    author.getText().trim(), tags.getText(), user);
            open(() -> details(novel));
        } catch (IOException e) {
            error("Import failed: " + e.getMessage());
        }
    }

    public void info(String message) {
        JOptionPane.showMessageDialog(this, message, "Novel Hub", JOptionPane.PLAIN_MESSAGE);
    }

    public void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Novel Hub", JOptionPane.WARNING_MESSAGE);
    }

    public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Novel Hub", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }
}
