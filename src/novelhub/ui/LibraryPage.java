package novelhub.ui;

import novelhub.model.Novel;

import java.util.*;
import java.util.List;

/** The star tab: books in progress and favourites. */
public class LibraryPage extends Page {
    public LibraryPage(App app) {
        super(app);
        Widgets.Column body = scrollingColumn();
        List<Novel> reading = find(app.user().getProgress().keySet());
        Collections.reverse(reading); // most recent first
        body.put(Widgets.label("Continue Reading", Theme.bold(20), Theme.TEXT), 14);
        body.put(new BookGrid(app, reading, "Nothing yet. Open any novel and it will appear here."), 26);
        body.put(Widgets.label("Favorites", Theme.bold(20), Theme.TEXT), 14);
        body.put(new BookGrid(app, find(app.user().getFavorites()),
                "Click a cover, then \"Add to Favorites\"."), 10);
    }

    private List<Novel> find(Collection<String> ids) {
        List<Novel> found = new ArrayList<>();
        for (String id : ids) {
            Novel n = app.novels().findById(id);
            if (n != null) found.add(n);
        }
        return found;
    }

    @Override
    public Art.Glyph tab() {
        return Art.Glyph.STAR;
    }
}
