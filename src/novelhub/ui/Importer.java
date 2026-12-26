package novelhub.ui;

import novelhub.data.NovelRepository;
import novelhub.data.TextFiles;
import novelhub.model.Novel;
import novelhub.model.User;

import java.io.IOException;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns one long .txt file into a novel, splitting it at lines such as "Chapter 3". */
public final class Importer {
    private static final Pattern HEADING = Pattern.compile(
            "(?im)^[ \\t]*((chapter|part|stave|letter)[ \\t]+([0-9]+|[ivxlc]+)\\b[^\\n]{0,80})$");

    private Importer() { }

    public static Novel importFile(NovelRepository repo, Path file, String title, String author,
                                   String tags, User user) throws IOException {
        String text = TextFiles.read(file);
        if (text.trim().isEmpty()) throw new IOException("The file is empty");
        Novel novel = repo.create(title, author, tags, user.canPublish() ? user.getUsername() : "");
        Matcher m = HEADING.matcher(text);
        String heading = "Beginning";
        int from = 0;
        while (m.find()) {
            add(repo, novel, heading, text.substring(from, m.start()));
            heading = m.group(1).trim();
            from = m.end();
        }
        add(repo, novel, from == 0 ? title : heading, text.substring(from));
        return novel;
    }

    private static void add(NovelRepository repo, Novel novel, String title, String body) throws IOException {
        if (!body.trim().isEmpty()) repo.saveChapter(novel, novel.getChapterCount(), title, body);
    }
}
