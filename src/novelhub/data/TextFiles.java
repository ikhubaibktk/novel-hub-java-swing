package novelhub.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/** Small helpers for reading and writing UTF-8 text files. */
public final class TextFiles {
    private TextFiles() { }

    public static String read(Path file) throws IOException {
        String s = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        if (s.startsWith("\uFEFF")) s = s.substring(1); // Notepad byte-order mark
        return s.replace("\r\n", "\n").replace('\r', '\n');
    }

    /** Writes to a temporary file first, so a crash cannot leave a half-written file. */
    public static void write(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(temp, content.getBytes(StandardCharsets.UTF_8));
        Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
