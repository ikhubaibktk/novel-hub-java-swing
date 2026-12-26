package novelhub.data;

import novelhub.model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;
import java.util.*;

/** Accounts are text files in data/users. Passwords are stored as salted hashes, never as text. */
public class UserRepository {
    private final Path root;

    public UserRepository(Path root) throws IOException {
        this.root = root;
        Files.createDirectories(root);
    }

    private Path file(String username) {
        return root.resolve("u-" + username.toLowerCase(Locale.ROOT) + ".txt");
    }

    /** Creates an account. Throws IllegalArgumentException with a message fit to show the user. */
    public User register(String username, String password, boolean author) throws IOException {
        if (!username.matches("[A-Za-z0-9_]{3,20}"))
            throw new IllegalArgumentException("Username: 3-20 letters, digits or _");
        if (password.length() < 4) throw new IllegalArgumentException("Password: at least 4 characters");
        if (Files.exists(file(username))) throw new IllegalArgumentException("That username is taken");
        User user = author ? new Author(username) : new Reader(username);
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        String salt = Base64.getEncoder().encodeToString(bytes);
        user.setCredentials(salt, hash(salt, password));
        save(user);
        return user;
    }

    public User login(String username, String password) throws IOException {
        if (username.matches("[A-Za-z0-9_]{3,20}") && Files.exists(file(username))) {
            User user = load(username);
            if (hash(user.getSalt(), password).equals(user.getPasswordHash())) return user;
        }
        throw new IllegalArgumentException("Wrong username or password");
    }

    private User load(String username) throws IOException {
        List<String> lines = Arrays.asList(TextFiles.read(file(username)).split("\n"));
        Map<String, String> fields = new HashMap<>();
        for (String line : lines) {
            int eq = line.indexOf('=');
            if (eq > 0 && !line.startsWith("progress=")) fields.put(line.substring(0, eq), line.substring(eq + 1));
        }
        String name = fields.getOrDefault("username", username);
        User user = "Author".equals(fields.get("type")) ? new Author(name) : new Reader(name);
        user.setCredentials(fields.getOrDefault("salt", ""), fields.getOrDefault("password", ""));
        user.setFontSize(Integer.parseInt(fields.getOrDefault("fontSize", "18")));
        if (user instanceof Author)
            ((Author) user).setPublishedChapters(Integer.parseInt(fields.getOrDefault("published", "0")));
        for (String id : fields.getOrDefault("favorites", "").split(","))
            if (!id.isEmpty()) user.getFavorites().add(id);
        for (String key : fields.getOrDefault("finished", "").split(","))
            if (!key.isEmpty()) user.getFinishedChapters().add(key);
        for (String line : lines) {
            if (!line.startsWith("progress=")) continue;
            String[] p = line.substring("progress=".length()).split(",");
            user.setProgress(p[0], Integer.parseInt(p[1]), Double.parseDouble(p[2]));
        }
        return user;
    }

    public void save(User user) throws IOException {
        StringBuilder s = new StringBuilder();
        s.append("username=").append(user.getUsername()).append('\n');
        s.append("type=").append(user.getAccountType()).append('\n');
        s.append("salt=").append(user.getSalt()).append('\n');
        s.append("password=").append(user.getPasswordHash()).append('\n');
        s.append("fontSize=").append(user.getFontSize()).append('\n');
        if (user instanceof Author)
            s.append("published=").append(((Author) user).getPublishedChapters()).append('\n');
        s.append("favorites=").append(String.join(",", user.getFavorites())).append('\n');
        s.append("finished=").append(String.join(",", user.getFinishedChapters())).append('\n');
        user.getProgress().forEach((id, p) ->
                s.append("progress=").append(id).append(',').append(p.chapter).append(',').append(p.scroll).append('\n'));
        TextFiles.write(file(user.getUsername()), s.toString());
    }

    public boolean isEmpty() throws IOException {
        try (DirectoryStream<Path> files = Files.newDirectoryStream(root, "*.txt")) {
            return !files.iterator().hasNext();
        }
    }

    private static String hash(String salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            for (int i = 0; i < 20000; i++) h = md.digest(h);
            return Base64.getEncoder().encodeToString(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
