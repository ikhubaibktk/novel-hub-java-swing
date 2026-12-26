package novelhub;

import novelhub.data.TextNovelRepository;
import novelhub.data.UserRepository;
import novelhub.model.User;
import novelhub.ui.App;
import novelhub.ui.Theme;

import javax.swing.*;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                Path data = findData();
                TextNovelRepository novels = new TextNovelRepository(data.resolve("novels"));
                UserRepository users = new UserRepository(data.resolve("users"));
                seed(users);
                new App(novels, users).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Novel Hub could not start: " + e.getMessage());
            }
        });
    }

    /** First run only: the demo author account from the original app. */
    private static void seed(UserRepository users) throws IOException {
        if (users.isEmpty()) users.register("Saif", "1234", true);
    }

    /** Looks for the data folder in the working directory, then beside the jar or class folder. */
    private static Path findData() throws IOException {
        Path local = Paths.get("data");
        if (Files.isDirectory(local.resolve("novels"))) return local;
        try {
            Path code = Paths.get(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            for (Path p = code.getParent(); p != null; p = p.getParent()) {
                if (Files.isDirectory(p.resolve("data").resolve("novels"))) return p.resolve("data");
            }
        } catch (URISyntaxException e) {
            throw new IOException(e);
        }
        throw new IOException("Cannot find the data/novels folder. Run the program from the NovelHub folder.");
    }
}
