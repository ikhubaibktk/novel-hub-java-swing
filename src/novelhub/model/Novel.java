package novelhub.model;

import java.util.*;

/** Novel details. Chapter text stays on disk until it is opened. */
public class Novel {
    private final String id;
    private String title;
    private String author;
    private String owner;
    private final List<String> tags = new ArrayList<>();
    private final List<String> chapterTitles = new ArrayList<>();

    public Novel(String id, String title, String author, String owner) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.owner = owner;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getOwner() { return owner; }
    public List<String> getTags() { return tags; }
    public List<String> getChapterTitles() { return chapterTitles; }
    public int getChapterCount() { return chapterTitles.size(); }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }

    public void setTags(String commaSeparated) {
        tags.clear();
        for (String t : commaSeparated.split(",")) {
            String tag = t.trim().toLowerCase(Locale.ROOT);
            if (!tag.isEmpty() && !tags.contains(tag)) tags.add(tag);
        }
    }

    public boolean isOwnedBy(User user) {
        return user.canPublish() && user.getUsername().equalsIgnoreCase(owner);
    }

    public boolean matches(String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        return title.toLowerCase(Locale.ROOT).contains(q) || author.toLowerCase(Locale.ROOT).contains(q);
    }
}
