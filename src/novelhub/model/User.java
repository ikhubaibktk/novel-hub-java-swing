package novelhub.model;

import java.util.*;

/** Base class for every account. Reader and Author specialise it. */
public abstract class User {
    private static final int[] RANK_POINTS = {0, 10, 30, 75, 150};
    private static final String[] RANK_NAMES = {"I", "II", "III", "IV", "V"};

    private final String username;
    private String passwordHash = "";
    private String salt = "";
    private int fontSize = 18;
    private final Set<String> favorites = new LinkedHashSet<>();
    /** Most recently read novel is last. */
    private final LinkedHashMap<String, Progress> progress = new LinkedHashMap<>();
    private final Set<String> finishedChapters = new HashSet<>();

    protected User(String username) {
        this.username = username;
    }

    public abstract String getAccountType();

    public abstract boolean canPublish();

    public int getPoints() {
        return finishedChapters.size();
    }

    private int rankIndex() {
        int i = 0;
        while (i + 1 < RANK_POINTS.length && getPoints() >= RANK_POINTS[i + 1]) i++;
        return i;
    }

    public String getRank() {
        return RANK_NAMES[rankIndex()];
    }

    /** Points needed for the next rank, or -1 at the top rank. */
    public int getNextRankPoints() {
        int i = rankIndex();
        return i + 1 < RANK_POINTS.length ? RANK_POINTS[i + 1] : -1;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }

    public void setCredentials(String salt, String passwordHash) {
        this.salt = salt;
        this.passwordHash = passwordHash;
    }

    public int getFontSize() { return fontSize; }

    public void setFontSize(int size) {
        fontSize = Math.max(13, Math.min(32, size));
    }

    public Set<String> getFavorites() { return favorites; }
    public boolean isFavorite(String novelId) { return favorites.contains(novelId); }

    public void toggleFavorite(String novelId) {
        if (!favorites.remove(novelId)) favorites.add(novelId);
    }

    public Map<String, Progress> getProgress() { return progress; }
    public Progress getProgress(String novelId) { return progress.get(novelId); }

    public void setProgress(String novelId, int chapter, double scroll) {
        progress.remove(novelId); // re-insert so it becomes the most recent
        progress.put(novelId, new Progress(chapter, scroll));
    }

    public Set<String> getFinishedChapters() { return finishedChapters; }

    public void markFinished(String novelId, int chapter) {
        finishedChapters.add(novelId + ":" + chapter);
    }

    public int finishedCount(String novelId) {
        int n = 0;
        for (String key : finishedChapters) if (key.startsWith(novelId + ":")) n++;
        return n;
    }

    public void forget(String novelId) {
        favorites.remove(novelId);
        progress.remove(novelId);
        finishedChapters.removeIf(k -> k.startsWith(novelId + ":"));
    }

    /** Where the user stopped reading. */
    public static final class Progress {
        public final int chapter;
        public final double scroll;

        public Progress(int chapter, double scroll) {
            this.chapter = chapter;
            this.scroll = scroll;
        }
    }
}
