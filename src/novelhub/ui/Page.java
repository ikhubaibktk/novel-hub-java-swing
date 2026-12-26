package novelhub.ui;

import javax.swing.*;
import java.awt.*;

/** Base class for every screen. */
public abstract class Page extends JPanel {
    protected final App app;

    protected Page(App app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(Theme.BG);
    }

    /** Which bottom-bar button is highlighted. */
    public Art.Glyph tab() {
        return null;
    }

    /** Return false to stay on this screen, for example when there are unsaved changes. */
    public boolean canLeave() {
        return true;
    }

    /** Called just before the screen is replaced or the window closes. */
    public void onLeave() { }

    /** Called once the screen is visible. */
    public void onShow() { }

    protected Widgets.Column scrollingColumn() {
        Widgets.Column column = new Widgets.Column();
        add(Widgets.scroll(column), BorderLayout.CENTER);
        return column;
    }
}
