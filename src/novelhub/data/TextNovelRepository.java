package novelhub.data;

import novelhub.model.Novel;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * One folder per novel:
 *   data/novels/treasure-island/info.txt   (title, author, tags, owner)
 *   data/novels/treasure-island/001.txt    (first line = chapter title, then the text)
 */
public class TextNovelRepository implements NovelRepository {
    private final Path root;
    private final Map<String, Novel> novels = new HashMap<>();

    public TextNovelRepository(Path root) throws IOException {
        this.root = root;
        Files.createDirectories(root);
        try (DirectoryStream<Path> dirs = Files.newDirectoryStream(root, Files::isDirectory)) {
            for (Path dir : dirs) {
                try {
                    load(dir);
                } catch (IOException e) {
                    System.err.println("Skipping " + dir + ": " + e.getMessage());
                }
            }
        }
    }

    private void load(Path dir) throws IOException {
        Path info = dir.resolve("info.txt");
        if (!Files.exists(info)) return;
        Map<String, String> fields = new HashMap<>();
        for (String line : TextFiles.read(info).split("\n")) {
            int eq = line.indexOf('=');
            if (eq > 0) fields.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
        }
        String id = dir.getFileName().toString();
        Novel novel = new Novel(id, fields.getOrDefault("title", id),
                fields.getOrDefault("author", "Unknown"), fields.getOrDefault("owner", ""));
        novel.setTags(fields.getOrDefault("tags", ""));
        for (int i = 0; Files.exists(chapterFile(id, i)); i++) {
            String text = TextFiles.read(chapterFile(id, i));
            int end = text.indexOf('\n');
            novel.getChapterTitles().add((end < 0 ? text : text.substring(0, end)).trim());
        }
        novels.put(id, novel);
    }

    private Path chapterFile(String id, int index) {
        return root.resolve(id).resolve(String.format("%03d.txt", index + 1));
    }

    /** Optional picture: drop cover.png or cover.jpg into a novel's folder. */
    public Path findCover(Novel novel) {
        for (String name : new String[]{"cover.png", "cover.jpg"}) {
            Path p = root.resolve(novel.getId()).resolve(name);
            if (Files.exists(p)) return p;
        }
        return null;
    }

    @Override
    public List<Novel> findAll() {
        List<Novel> all = new ArrayList<>(novels.values());
        all.sort(Comparator.comparing(n -> n.getTitle().toLowerCase(Locale.ROOT)));
        return all;
    }

    @Override
    public Novel findById(String id) {
        return novels.get(id);
    }

    @Override
    public String readChapter(Novel novel, int index) throws IOException {
        String text = TextFiles.read(chapterFile(novel.getId(), index));
        int end = text.indexOf('\n');
        return end < 0 ? "" : text.substring(end + 1).trim();
    }

    @Override
    public Novel create(String title, String author, String tags, String owner) throws IOException {
        String base = title.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        base = "n-" + (base.length() > 40 ? base.substring(0, 40) : base);
        String id = base;
        for (int n = 2; Files.exists(root.resolve(id)); n++) id = base + "-" + n;
        Novel novel = new Novel(id, title, author, owner);
        novel.setTags(tags);
        saveDetails(novel);
        novels.put(id, novel);
        return novel;
    }

    @Override
    public void saveDetails(Novel n) throws IOException {
        TextFiles.write(root.resolve(n.getId()).resolve("info.txt"),
                "title=" + oneLine(n.getTitle()) + "\nauthor=" + oneLine(n.getAuthor())
                        + "\ntags=" + oneLine(String.join(",", n.getTags())) + "\nowner=" + n.getOwner() + "\n");
    }

    private static String oneLine(String s) {
        return s.replaceAll("[\\r\\n]+", " ").trim();
    }

    @Override
    public void saveChapter(Novel novel, int index, String title, String text) throws IOException {
        TextFiles.write(chapterFile(novel.getId(), index), oneLine(title) + "\n\n" + text.trim() + "\n");
        if (index == novel.getChapterCount()) novel.getChapterTitles().add(oneLine(title));
        else novel.getChapterTitles().set(index, oneLine(title));
    }

    @Override
    public void deleteChapter(Novel novel, int index) throws IOException {
        Files.delete(chapterFile(novel.getId(), index));
        for (int i = index + 1; i < novel.getChapterCount(); i++) {
            Files.move(chapterFile(novel.getId(), i), chapterFile(novel.getId(), i - 1));
        }
        novel.getChapterTitles().remove(index);
    }

    @Override
    public void delete(Novel novel) throws IOException {
        try (Stream<Path> paths = Files.walk(root.resolve(novel.getId()))) {
            for (Path p : (Iterable<Path>) paths.sorted(Comparator.reverseOrder())::iterator) Files.delete(p);
        }
        novels.remove(novel.getId());
    }
}
