package novelhub.model;

/** An author can read like anyone else, and can also publish and edit novels. */
public class Author extends User {
    private int publishedChapters;

    public Author(String username) {
        super(username);
    }

    @Override
    public String getAccountType() {
        return "Author";
    }

    @Override
    public boolean canPublish() {
        return true;
    }

    /** Publishing counts for more than reading. */
    @Override
    public int getPoints() {
        return super.getPoints() + 5 * publishedChapters;
    }

    public int getPublishedChapters() {
        return publishedChapters;
    }

    public void setPublishedChapters(int publishedChapters) {
        this.publishedChapters = publishedChapters;
    }
}
